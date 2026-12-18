import type { TypeOrmModuleOptions } from '@nestjs/typeorm';

import { DocumentRow } from '../entities/document-row.entity';
import { MYSQL_REPLICA_DATA_SOURCE } from './mysql.constant';

export class MysqlConfig {
  static options({
    role,
  }: {
    role: 'PRIMARY' | 'REPLICA';
  }): TypeOrmModuleOptions {
    const port = Number(process.env[`${role}_DB_PORT`] ?? '3306');
    if (!Number.isInteger(port) || port < 1 || port > 65535) {
      throw new Error(`${role}_DB_PORT must be an integer between 1 and 65535`);
    }

    return {
      name: role === 'REPLICA' ? MYSQL_REPLICA_DATA_SOURCE : undefined,
      type: 'mysql',
      host: this.setting({ name: `${role}_DB_HOST` }),
      port,
      username: this.setting({ name: `${role}_DB_USER` }),
      password: this.setting({ name: `${role}_DB_PASSWORD` }),
      database: this.setting({ name: 'DB_NAME' }),
      entities: [DocumentRow],
      charset: 'utf8mb4',
      timezone: 'Z',
      supportBigNumbers: true,
      bigNumberStrings: true,
      synchronize: false,
    };
  }

  private static setting({ name }: { name: string }): string {
    const value = process.env[name];
    if (!value) {
      throw new Error(`${name} is required`);
    }

    return value;
  }
}
