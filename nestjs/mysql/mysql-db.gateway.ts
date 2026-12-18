import { Injectable } from '@nestjs/common';
import { InjectDataSource } from '@nestjs/typeorm';
import type {
  DataSource,
  EntityManager,
  EntityTarget,
  ObjectLiteral,
  Repository,
} from 'typeorm';

@Injectable()
export class MysqlDbGateway {
  constructor(@InjectDataSource() private readonly primary: DataSource) {}

  getPrimaryDataSource(): DataSource {
    return this.primary;
  }

  primaryRepository<Entity extends ObjectLiteral>({
    target,
    transactionManager,
  }: {
    target: EntityTarget<Entity>;
    transactionManager?: EntityManager;
  }): Repository<Entity> {
    return (transactionManager ?? this.primary).getRepository(target);
  }
}
