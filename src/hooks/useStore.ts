import { useState, useEffect } from 'react';
import { getState, subscribe } from '../store/appStore';

export function useStore() {
  const [, forceUpdate] = useState(0);

  useEffect(() => {
    const unsub = subscribe(() => forceUpdate((n) => n + 1));
    return () => { unsub(); };
  }, []);

  return getState();
}
