import { Injectable } from '@nestjs/common';
import type { EntityManager } from 'typeorm';

import { DocumentRow } from './entities/document-row.entity';
import { MysqlDbGateway } from './mysql/mysql-db.gateway';
import type { DocumentSnapshot } from './types/document.type';

@Injectable()
export class PrimaryDocumentsRepository {
  constructor(private readonly dbGateway: MysqlDbGateway) {}

  async rename({
    id,
    title,
    transactionManager,
  }: {
    id: string;
    title: string;
    transactionManager: EntityManager;
  }): Promise<DocumentSnapshot | null> {
    const repository = this.dbGateway.primaryRepository({
      target: DocumentRow,
      transactionManager,
    });
    const result = await repository.update({ id }, { title });
    if (result.affected === 0) {
      return null;
    }

    const row = await repository.findOneByOrFail({ id });
    return { id: row.id, title: row.title };
  }
}
