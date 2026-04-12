import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';
import { setApiAuthToken } from '../shared/api/client';

afterEach(() => {
  cleanup();
  window.localStorage.clear();
  setApiAuthToken(null);
});
