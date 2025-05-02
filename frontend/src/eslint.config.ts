// @ts-check

import eslint from '@eslint/js';
import tseslint from 'typescript-eslint';

import eslintPluginPrettierRecommended from 'eslint-plugin-prettier/recommended';

export default tseslint.config(eslint.configs.recommended, tseslint.configs.recommended);

module.exports = [
  // Any other config imports go at the top
  eslintPluginPrettierRecommended,
];
