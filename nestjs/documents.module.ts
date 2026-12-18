import { Module } from '@nestjs/common';

import { DocumentsController } from './documents.controller';
import { DocumentsRepository } from './documents.repository';
import { DocumentsService } from './documents.service';
import { PrimaryDocumentsRepository } from './primary-documents.repository';

@Module({
  controllers: [DocumentsController],
  providers: [
    DocumentsRepository,
    PrimaryDocumentsRepository,
    DocumentsService,
  ],
})
export class DocumentsModule {}
