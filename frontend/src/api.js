import React from 'react';
import { showError } from './alerts';

const API_BASE = process.env.REACT_APP_API_URL || '';

export async function api(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  });
  const contentType = response.headers.get('content-type') || '';
  const result = contentType.includes('application/json')
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const message = typeof result === 'string' ? result : result.message;
    throw new Error(message || `Error HTTP ${response.status}`);
  }
  return result;
}

export function useResource(path, notifyError = false) {
  const [data, setData] = React.useState([]);
  const [error, setError] = React.useState('');

  const reload = React.useCallback(async () => {
    try {
      setError('');
      setData(await api(path));
    } catch (requestError) {
      setError(requestError.message);
      if (notifyError) {
        void showError(requestError);
      }
    }
  }, [notifyError, path]);

  React.useEffect(() => {
    reload();
  }, [reload]);

  return { data, error, reload };
}