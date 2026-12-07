import { useMemo } from 'react';
import { api } from '../api';
import type { Resources } from '../types';
import { useAsync } from './useAsync';

/** Rooms, staff and equipment plus quick lookups by id (to show names instead of ids). */
export function useResources(managementView = false) {
  const state = useAsync<Resources>(() => api.getResources(managementView), [managementView]);
  const lookup = useMemo(() => {
    const r = state.data;
    return {
      room: (id: string) => r?.rooms.find((x) => x.id === id)?.name ?? id,
      person: (id: string) => r?.staff.find((x) => x.id === id),
      equipment: (id: string) => r?.equipment.find((x) => x.id === id)?.name ?? id,
    };
  }, [state.data]);
  return { ...state, lookup };
}
