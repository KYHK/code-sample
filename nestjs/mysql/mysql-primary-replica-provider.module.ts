import { Global, Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';

import { MysqlConfig } from './mysql-config';
import { MysqlDbGateway } from './mysql-db.gateway';
import { MYSQL_REPLICA_DATA_SOURCE } from './mysql.constant';

@Global()
@Module({
  imports: [
    TypeOrmModule.forRootAsync({
      useFactory: () => MysqlConfig.options({ role: 'PRIMARY' }),
    }),
    TypeOrmModule.forRootAsync({
      name: MYSQL_REPLICA_DATA_SOURCE,
      useFactory: () => MysqlConfig.options({ role: 'REPLICA' }),
    }),
  ],
  providers: [MysqlDbGateway],
  exports: [MysqlDbGateway],
})
export class MysqlPrimaryReplicaProviderModule {}
