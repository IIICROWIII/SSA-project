import { httpApi } from './httpApi';
import { mockApi } from './mockApi';
import type { SurgiFlowApi } from './types';

/** true until the backend is ready. Set VITE_USE_MOCKS=false in .env.local to use the real API. */
export const USING_MOCKS = import.meta.env.VITE_USE_MOCKS !== 'false';

export const api: SurgiFlowApi = USING_MOCKS ? mockApi : httpApi;

export { ApiError, session } from './types';
export { resetMockData } from './mockApi';
