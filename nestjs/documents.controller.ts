import { Body, Controller, Get, Param, Patch } from '@nestjs/common';
import { plainToInstance } from 'class-transformer';

import { DocumentsService } from './documents.service';
import {
  DocumentIdReqDto,
  DocumentResDto,
  RenameDocumentReqDto,
} from './dto/document.dto';

@Controller('documents')
export class DocumentsController {
  constructor(private readonly documents: DocumentsService) {}

  @Get(':id')
  async get(@Param() { id }: DocumentIdReqDto): Promise<DocumentResDto> {
    return plainToInstance(DocumentResDto, await this.documents.get({ id }));
  }

  @Patch(':id')
  async rename(
    @Param() { id }: DocumentIdReqDto,
    @Body() reqDto: RenameDocumentReqDto,
  ): Promise<DocumentResDto> {
    return plainToInstance(
      DocumentResDto,
      await this.documents.rename({ id, reqDto }),
    );
  }
}
