import { execFile } from 'node:child_process';
import { resolve } from 'node:path';
import { promisify } from 'node:util';

export class MysqlTestFixture {
  private readonly execFile = promisify(execFile);

  configureApp(): void {
    Object.assign(process.env, {
      DB_NAME: 'documents',
      PRIMARY_DB_HOST: 'localhost',
      PRIMARY_DB_PORT: '13306',
      PRIMARY_DB_USER: 'sample_writer',
      PRIMARY_DB_PASSWORD: 'local-writer-only',
      REPLICA_DB_HOST: 'localhost',
      REPLICA_DB_PORT: '13307',
      REPLICA_DB_USER: 'sample_reader',
      REPLICA_DB_PASSWORD: 'local-reader-only',
    });
  }

  async query({
    server,
    sql,
  }: {
    server: 'primary' | 'replica';
    sql: string;
  }): Promise<string> {
    const { stdout } = await this.execFile(
      'docker',
      [
        'compose',
        '--env-file',
        '/dev/null',
        '-p',
        'code-sample-mysql',
        '-f',
        'compose.test.yaml',
        'exec',
        '-T',
        server,
        'sh',
        '-c',
        'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql --user=root -Nse "$1"',
        'sh',
        sql,
      ],
      { cwd: resolve(__dirname, '../../..'), timeout: 30_000 },
    );

    return stdout.trim();
  }

  async waitForReplica(): Promise<void> {
    const gtids = await this.query({
      server: 'primary',
      sql: 'SELECT @@GLOBAL.gtid_executed',
    });
    const result = await this.query({
      server: 'replica',
      sql: `SELECT WAIT_FOR_EXECUTED_GTID_SET('${gtids}', 20)`,
    });
    if (result !== '0') {
      throw new Error(
        `Replica did not reach Primary GTIDs (result: ${result})`,
      );
    }
  }

  async timestamps({
    server,
    id,
  }: {
    server: 'primary' | 'replica';
    id: bigint;
  }): Promise<{ createdAt: string; updatedAt: string }> {
    const row = await this.query({
      server,
      sql: `SELECT created_at, updated_at FROM documents.documents WHERE id = ${id}`,
    });
    const [createdAt, updatedAt] = row.split('\t');
    if (!createdAt || !updatedAt) {
      throw new Error(`Timestamps missing for document ${id} on ${server}`);
    }

    return { createdAt, updatedAt };
  }
}
