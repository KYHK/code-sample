import { randomUUID } from 'node:crypto';

import type { INestApplication } from '@nestjs/common';
import { NestFactory } from '@nestjs/core';
import 'reflect-metadata';

import { AppModule } from '../app.module';
import { MysqlTestFixture } from './support/mysql-test-fixture';

describe('Documents API with MySQL replication', () => {
  const mysql = new MysqlTestFixture();
  const maximumId = 9_223_372_036_854_775_807n;
  const adjacentId = '9223372036854775806';
  let app: INestApplication | undefined;
  let baseUrl: string;

  beforeAll(async () => {
    mysql.configureApp();
    await mysql.waitForReplica();
    app = await NestFactory.create(AppModule, {
      abortOnError: false,
      logger: ['error', 'warn'],
    });
    await app.listen(0, 'localhost');
    baseUrl = await app.getUrl();
  });

  afterAll(async () => {
    await app?.close();
  });

  async function request({
    id,
    method = 'GET',
    body,
  }: {
    id: string;
    method?: 'GET' | 'PATCH';
    body?: Record<string, unknown>;
  }): Promise<{ status: number; body: unknown }> {
    const response = await fetch(
      `${baseUrl}/documents/${encodeURIComponent(id)}`,
      {
        method,
        headers:
          body === undefined
            ? undefined
            : { 'content-type': 'application/json' },
        body: body === undefined ? undefined : JSON.stringify(body),
        signal: AbortSignal.timeout(5_000),
      },
    );
    const payload: unknown = await response.json();
    return { status: response.status, body: payload };
  }

  it('accepts the minimum ID and canonicalizes signed IDs with leading zeros', async () => {
    const minimumId = '-9223372036854775808';
    expect(await request({ id: minimumId })).toMatchObject({
      status: 200,
      body: { id: minimumId },
    });
    expect(await request({ id: '+01' })).toMatchObject({
      status: 200,
      body: { id: '1' },
    });
  });

  it.each([
    'document',
    '1.5',
    '0x1',
    '9223372036854775808',
    '-9223372036854775809',
  ])('rejects the invalid ID %s on GET and PATCH', async (id) => {
    expect(await request({ id })).toMatchObject({ status: 400 });
    expect(
      await request({ id, method: 'PATCH', body: { title: 'Invalid ID' } }),
    ).toMatchObject({ status: 400 });
  });

  it('returns 404 for a missing document on GET and PATCH', async () => {
    expect(await request({ id: '2' })).toMatchObject({ status: 404 });
    expect(
      await request({ id: '2', method: 'PATCH', body: { title: 'Missing' } }),
    ).toMatchObject({ status: 404 });
  });

  it.each([
    ['missing title', {}],
    ['null title', { title: null }],
    ['numeric title', { title: 42 }],
    ['whitespace-only title', { title: '  ' }],
    ['overlong title', { title: 'a'.repeat(256) }],
    ['embedded null', { title: 'a\0b' }],
    ['unexpected field', { title: 'Valid title', id: '2' }],
  ])('rejects a PATCH with %s', async (_, body) => {
    expect(
      await request({ id: maximumId.toString(), method: 'PATCH', body }),
    ).toMatchObject({ status: 400 });
  });

  it('keeps the Replica stale during a Primary update and replicates only the target row', async () => {
    const id = maximumId.toString();
    const title = `라우팅 테스트 ${randomUUID()}`;
    const update = { id, method: 'PATCH' as const, body: { title } };
    const expected = { status: 200, body: { id, title } };
    const original = await request({ id });
    expect(original).toMatchObject({ status: 200, body: { id } });
    const adjacent = await request({ id: adjacentId });
    expect(adjacent).toMatchObject({ status: 200, body: { id: adjacentId } });
    expect(
      await mysql.query({
        server: 'replica',
        sql: 'SELECT @@GLOBAL.super_read_only',
      }),
    ).toBe('1');
    const before = await mysql.timestamps({ server: 'primary', id: maximumId });
    expect(
      before.updatedAt.localeCompare(before.createdAt),
    ).toBeGreaterThanOrEqual(0);

    try {
      await mysql.query({ server: 'replica', sql: 'STOP REPLICA SQL_THREAD' });
      const longestTitle = '💡'.repeat(255);
      expect(
        await request({ id, method: 'PATCH', body: { title: longestTitle } }),
      ).toEqual({ status: 200, body: { id, title: longestTitle } });
      expect(await request(update)).toEqual(expected);

      const after = await mysql.timestamps({
        server: 'primary',
        id: maximumId,
      });
      expect(after.createdAt).toBe(before.createdAt);
      expect(after.updatedAt.localeCompare(before.updatedAt)).toBeGreaterThan(
        0,
      );
      expect(await request(update)).toEqual(expected);
      expect(
        await mysql.timestamps({ server: 'primary', id: maximumId }),
      ).toEqual(after);
      expect(await request({ id })).toEqual(original);
      expect(
        await mysql.timestamps({ server: 'replica', id: maximumId }),
      ).toEqual(before);
    } finally {
      await mysql.query({ server: 'replica', sql: 'START REPLICA SQL_THREAD' });
    }

    await mysql.waitForReplica();
    expect(await request({ id })).toEqual(expected);
    expect(await request({ id: adjacentId })).toEqual(adjacent);
    expect(
      await mysql.timestamps({ server: 'replica', id: maximumId }),
    ).toEqual(await mysql.timestamps({ server: 'primary', id: maximumId }));
  });
});
