import { Exclude, Expose, Transform } from 'class-transformer';
import { IsString, Matches, NotContains } from 'class-validator';

export class DocumentIdReqDto {
  @Transform(
    ({ value }: { value: unknown }) => DocumentIdReqDto.parse({ value }),
    { toClassOnly: true },
  )
  @IsString({ message: 'id must be a signed 64-bit decimal integer' })
  id!: string;

  private static parse({ value }: { value: unknown }): string | undefined {
    if (typeof value !== 'string' || !/^[+-]?[0-9]+$/u.test(value)) {
      return undefined;
    }

    const id = BigInt(value);
    if (id < -9_223_372_036_854_775_808n || id > 9_223_372_036_854_775_807n) {
      return undefined;
    }

    return id.toString();
  }
}

export class RenameDocumentReqDto {
  @IsString()
  @Matches(/^(?=.*\S).{1,255}$/su, {
    message: 'title must be non-blank and have at most 255 characters',
  })
  @NotContains('\0', { message: 'title cannot contain a null character' })
  title!: string;
}

@Exclude()
export class DocumentResDto {
  @Expose()
  readonly id!: string;

  @Expose()
  readonly title!: string;
}
