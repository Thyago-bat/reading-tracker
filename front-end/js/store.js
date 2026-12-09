window.App = window.App || {};

App.Store = (function () {
  'use strict';

  const collections = ['countries', 'authors', 'themes', 'books', 'readings'];

  // Centraliza o fetch. A URL relativa usa o mesmo endereço que serve as páginas.
  async function request(path, method = 'GET', body) {
    const response = await fetch('/api/' + path, {
      method,
      cache: 'no-store',
      ...(body === undefined ? {} : {
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      }),
    });
    if (!response.ok) {
      const problem = await response.json().catch(() => ({}));
      const error = new Error(
        problem.message || App.Strings.messages.requestError.replace('{status}', response.status),
      );
      error.status = response.status;
      error.errors = problem.errors || [];
      throw error;
    }
    if (response.status !== 204) return response.json();
  }

  async function getAll() {
    const entries = await Promise.all(
      collections.map(async name => [name, await request(name)]),
    );
    return Object.fromEntries(entries);
  }

  function getBookReadings(id) {
    return request('books/' + id + '/readings');
  }

  function saveRecord(name, record) {
    if (record.id) return request(name + '/' + record.id, 'PUT', record);
    if (name === 'readings') return request('books/' + record.bookId + '/readings', 'POST', record);
    return request(name, 'POST', record);
  }

  function deleteRecord(name, id) {
    return request(name + '/' + id, 'DELETE');
  }

  async function reset() {
    await request('reset', 'POST');
    return getAll();
  }

  return { getAll, getBookReadings, saveRecord, deleteRecord, reset };
})();
