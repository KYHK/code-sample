import { Inject, Injectable, NotFoundException } from '@nestjs/common';

import { DocumentsRepository } from './documents.repository';
import type { RenameDocumentReqDto } from './dto/document.dto';
import { MysqlDbGateway } from './mysql/mysql-db.gateway';
import { PrimaryDocumentsRepository } from './primary-documents.repository';
import type { DocumentSnapshot, ReplicaDocuments } from './types/document.type';

@Injectable()
export class DocumentsService {
  constructor(
    @Inject(DocumentsRepository) private readonly reader: ReplicaDocuments,
    private readonly writer: PrimaryDocumentsRepository,
    private readonly dbGateway: MysqlDbGateway,
  ) {}

  async get({ id }: { id: string }): Promise<DocumentSnapshot> {
    const document = await this.reader.findDocumentById({ id });
    if (!document) {
      throw new NotFoundException('Document not found');
    }

    return document;
  }

  rename({
    id,
    reqDto,
  }: {
    id: string;
    reqDto: RenameDocumentReqDto;
  }): Promise<DocumentSnapshot> {
    return this.dbGateway
      .getPrimaryDataSource()
      .transaction(async (transactionManager) => {
        const document = await this.writer.rename({
          id,
          title: reqDto.title,
          transactionManager,
        });
        if (!document) {
          throw new NotFoundException('Document not found');
        }

        return document;
      });
  }
}
