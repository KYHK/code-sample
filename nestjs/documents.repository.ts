import { Injectable } from '@nestjs/common';
import { InjectDataSource } from '@nestjs/typeorm';
import type { DataSource } from 'typeorm';

import { DocumentRow } from './entities/document-row.entity';
import { MysqlReadEntityRepository } from './mysql/mysql-read-entity.repository';
import { MYSQL_REPLICA_DATA_SOURCE } from './mysql/mysql.constant';
import type { DocumentSnapshot, ReplicaDocuments } from './types/document.type';

@Injectable()
export class DocumentsRepository
  extends MysqlReadEntityRepository<DocumentRow>
  implements ReplicaDocuments
{
  constructor(
    @InjectDataSource(MYSQL_REPLICA_DATA_SOURCE) replica: DataSource,
  ) {
    super({ replica, target: DocumentRow });
  }

  async findDocumentById({
    id,
  }: {
    id: string;
  }): Promise<DocumentSnapshot | null> {
    const row = await this.findOneBy({ where: { id } });
    return row ? { id: row.id, title: row.title } : null;
  }
}
