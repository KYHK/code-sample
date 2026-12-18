import eslint from '@eslint/js';
import prettierRecommended from 'eslint-plugin-prettier/recommended';
import unusedImports from 'eslint-plugin-unused-imports';
import { defineConfig } from 'eslint/config';
import globals from 'globals';
import tseslint from 'typescript-eslint';

export default defineConfig([
  { ignores: ['dist/'] },
  {
    files: ['**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommendedTypeChecked,
      prettierRecommended,
    ],
    languageOptions: {
      globals: globals.node,
      parserOptions: {
        projectService: true,
        tsconfigRootDir: import.meta.dirname,
      },
    },
    plugins: { 'unused-imports': unusedImports },
    rules: {
      '@typescript-eslint/no-explicit-any': 'off',
      '@typescript-eslint/no-floating-promises': 'warn',
      '@typescript-eslint/no-unsafe-argument': 'warn',
      '@typescript-eslint/no-unused-vars': 'off',
      'no-unused-vars': 'off',
      'unused-imports/no-unused-imports': 'error',
      'unused-imports/no-unused-vars': [
        'warn',
        {
          vars: 'all',
          varsIgnorePattern: '^_',
          args: 'after-used',
          argsIgnorePattern: '^_',
        },
      ],
    },
  },
  {
    files: ['test/**/*.ts'],
    languageOptions: { globals: globals.jest },
  },
  {
    files: ['**/*.repository.ts'],
    rules: {
      'no-restricted-syntax': [
        'error',
        {
          selector: "ClassDeclaration[superClass.name='Repository']",
          message:
            'Application repositories must use composition instead of extending TypeORM Repository.',
        },
        {
          selector:
            "CallExpression[callee.type='MemberExpression'][callee.object.type='ThisExpression'][callee.property.name=/^(clear|create|decrement|delete|increment|insert|query|recover|remove|restore|save|softDelete|softRemove|update|upsert)$/]",
          message:
            'Inherited DML and raw queries are unavailable in Replica repositories. Use the Primary gateway for writes.',
        },
        {
          selector:
            "CallExpression[callee.type='MemberExpression'][callee.object.type='MemberExpression'][callee.object.object.type='ThisExpression'][callee.object.property.name='manager'][callee.property.name=/^(clear|create|decrement|delete|increment|insert|query|recover|remove|restore|save|softDelete|softRemove|update|upsert)$/]",
          message:
            'DML and raw queries are unavailable through the Replica manager. Use the Primary gateway for writes.',
        },
      ],
    },
  },
]);
