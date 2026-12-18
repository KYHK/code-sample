import {
  ClassSerializerInterceptor,
  Module,
  ValidationPipe,
} from '@nestjs/common';
import { APP_INTERCEPTOR, APP_PIPE } from '@nestjs/core';

import { DocumentsModule } from './documents.module';
import { MysqlPrimaryReplicaProviderModule } from './mysql/mysql-primary-replica-provider.module';

@Module({
  imports: [MysqlPrimaryReplicaProviderModule, DocumentsModule],
  providers: [
    {
      provide: APP_PIPE,
      useValue: new ValidationPipe({
        transform: true,
        whitelist: true,
        forbidNonWhitelisted: true,
      }),
    },
    { provide: APP_INTERCEPTOR, useClass: ClassSerializerInterceptor },
  ],
})
export class AppModule {}
