import type {
  DataSource,
  EntityTarget,
  FindOptionsWhere,
  ObjectLiteral,
  Repository,
} from 'typeorm';

export abstract class MysqlReadEntityRepository<Entity extends ObjectLiteral> {
  private readonly repository: Pick<Repository<Entity>, 'findOneBy'>;

  protected constructor({
    replica,
    target,
  }: {
    replica: DataSource;
    target: EntityTarget<Entity>;
  }) {
    this.repository = replica.getRepository(target);
  }

  protected findOneBy({
    where,
  }: {
    where: FindOptionsWhere<Entity>;
  }): Promise<Entity | null> {
    return this.repository.findOneBy(where);
  }
}
