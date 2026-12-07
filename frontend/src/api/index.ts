import { httpApi } from './httpApi';
import { mockApi } from './mockApi';
import type { SurgiFlowApi } from './types';

/** Use local demo data only when explicitly enabled; the real API is the default. */
export const USING_MOCKS = import.meta.env.VITE_USE_MOCKS === 'true';

export const api: SurgiFlowApi = USING_MOCKS ? mockApi : httpApi;

export { ApiError, session } from './types';
export { resetMockData } from './mockApi';
