window.App = window.App || {};
App.Main = (function () {
  'use strict';
  const { strings: S, text: t, error: translateError, compare, searchKey } = App.Locale,
    V = App.Validation;
  let db,
    sortKey = 'yearRead',
    sortDirection = -1,
    noticeTimer,
    searchQuery = '',
    activePage = 'readings',
    pages = { readings: 1, books: 1, authors: 1 };
  const $ = (selector, root = document) => root.querySelector(selector);
  const esc = value =>
    String(value ?? '').replace(
      /[&<>"']/g,
      char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char],
    );
  function notify(message) {
    const el = $('#notice');
    el.textContent = message;
    el.classList.add('show');
    clearTimeout(noticeTimer);
    noticeTimer = setTimeout(() => el.classList.remove('show'), 2800);
  }
  async function refresh() {
    db = await App.Store.getAll();
    App.CatalogFilters.refresh(db);
    render();
  }
  function render() {
    App.Render.all(db, sortKey, sortDirection, searchQuery, pages);
  }
  function field(label, id, control, full = false) {
    return `<div class="field${full ? ' full' : ''}" data-field="${id}"><label for="${id}">${label}</label>${control}<small data-error="${id}"></small></div>`;
  }
  function selectOptions(options, selected) {
    return options
      .map(
        o =>
          `<option value="${esc(o.value)}" ${selected === o.value ? 'selected' : ''}>${esc(o.label)}</option>`,
      )
      .join('');
  }
  function selectList(id, list, selected) {
    const options = [...list].sort((a, b) => compare(a.name, b.name));
    return `<select id="${id}"><option value="">${S.form.select}</option>${selectOptions(
      options.map(option => ({ value: option.id, label: option.name })), selected,
    )}</select>`;
  }
  function searchableChoices(id, title, placeholder, list, selected) {
    const options = [...list].sort((a, b) => compare(a.name, b.name));
    const choices = options.map(option => `<label class="choice">
      <input type="checkbox" value="${option.id}" ${selected.includes(option.id) ? 'checked' : ''}>
      <span>${esc(option.name)}</span></label>`).join('');
    return `<input type="search" id="${id}" placeholder="${esc(placeholder)}" data-choice-search>
      <div class="choice-list" role="group" aria-label="${esc(title)}">
        ${choices}<p class="choice-empty" ${choices ? 'hidden' : ''}>${t('No matching options')}</p>
      </div>`;
  }
  function openForm(kind, record = {}, extra = {}) {
    const editing = Boolean(record.id),
      fields = [];
    let title;
    if (kind === 'author') {
      title = editing ? S.titles.editAuthor : S.titles.addAuthor;
      fields.push(
        field(
          S.labels.name,
          'name',
          `<input id="name" maxlength="255" required value="${esc(record.name || '')}">`,
          true,
        ),
      );
      fields.push(
        field(
          S.labels.nationality,
          'countryId',
          selectList('countryId', db.countries.map(country => ({
            ...country, name: t(country.name),
          })), record.countryId || ''),
        ),
      );
      fields.push(
        field(
          S.labels.birthDate,
          'birthDate',
          `<input id="birthDate" type="date" value="${esc(record.birthDate || '')}">`,
        ),
      );
      fields.push(
        field(
          S.labels.deathDate,
          'deathDate',
          `<input id="deathDate" type="date" value="${esc(record.deathDate || '')}">`,
        ),
      );
    } else if (kind === 'book') {
      title = editing ? S.titles.editBook : S.titles.addBook;
      fields.push(
        field(
          S.labels.title,
          'title',
          `<input id="title" maxlength="255" required value="${esc(record.title || '')}">`,
          true,
        ),
      );
      fields.push(
        field(
          S.labels.authors,
          'authorIds',
          searchableChoices('authorIds', S.labels.authors, t('Search authors…'), db.authors, record.authorIds || []),
          true,
        ),
      );
      fields.push(
        field(
          S.labels.newAuthors,
          'newAuthors',
          `<textarea id="newAuthors" rows="2" placeholder="${S.form.newAuthorsHint}"></textarea>`,
          true,
        ),
      );
      fields.push(
        field(
          S.labels.publicationYear,
          'publicationYear',
          `<input id="publicationYear" type="number" step="1" placeholder="${S.form.publicationYearHint}" value="${esc(record.publicationYear ?? '')}">`,
        ),
      );
      fields.push(
        field(
          S.labels.form,
          'form',
          `<select id="form"><option value="">${S.form.select}</option>${selectOptions(
            S.forms.map(x => ({ value: x, label: t(x) })),
            record.form || '',
          )}</select>`,
        ),
      );
      fields.push(
        field(
          S.labels.mode,
          'mode',
          `<select id="mode"><option value="">${S.form.select}</option>${selectOptions(
            S.modes.map(x => ({ value: x, label: t(x) })),
            record.mode || '',
          )}</select>`,
        ),
      );
      fields.push(
        field(
          S.labels.content,
          'content',
          `<select id="content"><option value="">${S.form.select}</option>${selectOptions(
            S.contents.map(x => ({ value: x, label: t(x) })),
            record.content || '',
          )}</select>`,
        ),
      );
      fields.push(
        field(
          S.labels.themes,
          'themeIds',
          searchableChoices('themeIds', S.labels.themes, t('Search themes…'), db.themes, record.themeIds || []),
          true,
        ),
      );
      fields.push(
        field(
          S.labels.newThemes,
          'newThemes',
          `<input id="newThemes" placeholder="${S.form.newThemesHint}">`,
          true,
        ),
      );
      if (!editing) {
        fields.push(`<div class="section-title">${S.form.optionalFirstReading}</div>`);
        fields.push(
          field(
            S.labels.firstReading,
            'firstReading',
            `<select id="firstReading"><option value="no">${S.form.no}</option><option value="yes">${S.form.yes}</option></select>`,
          ),
        );
        fields.push(readingFields({ status: 'Want to read' }, 'first-'));
      }
    } else {
      title = editing ? S.titles.editReading : S.titles.addReading;
      fields.push(
        field(
          S.labels.book,
          'bookId',
          selectList(
            'bookId',
            db.books.map(b => ({ id: b.id, name: b.title })),
            record.bookId || extra.bookId || '',
          ),
          true,
        ),
      );
      fields.push(readingFields(record));
    }
    const kicker = { author: 'Author', book: 'Book', reading: 'Reading record' };
    $('#form-kicker').textContent = t(kicker[kind]).toUpperCase();
    $('#form-title').textContent = title;
    $('#form-fields').innerHTML = fields.join('');
    const form = $('#editor-form');
    form.dataset.kind = kind;
    form.dataset.id = record.id || '';
    form.dataset.first = kind === 'book' && !editing ? 'true' : 'false';
    if (kind === 'book' && !editing) toggleFirstReading();
    if (kind === 'reading') {
      updateReadingFields(record.status || 'Want to read', '');
      $('#status').dataset.previousStatus = record.status || 'Want to read';
    }
    if (kind === 'book' && !editing) $('#first-status').dataset.previousStatus = 'Want to read';
    $('#editor').showModal();
  }
  function readingFields(record = {}, prefix = '') {
    const status = record.status || 'Want to read';
    return (
      `<div ${prefix ? 'id="first-details"' : ''} class="section-title">${prefix ? S.form.firstReadingDetails : S.form.readingDetails}</div>` +
      field(
        S.labels.status,
        `${prefix}status`,
        `<select id="${prefix}status">${selectOptions(
          S.statuses.map(x => ({ value: x, label: t(x) })),
          status,
        )}</select>`,
      ) +
      field(
        S.labels.yearRead,
        `${prefix}yearRead`,
        `<input id="${prefix}yearRead" type="number" step="1" value="${esc(record.yearRead ?? '')}">`,
      ) +
      field(
        S.labels.grade,
        `${prefix}grade`,
        `<input id="${prefix}grade" type="number" min="0" max="10" step="0.5" value="${esc(record.grade ?? '')}">`,
      ) +
      field(
        S.labels.priority,
        `${prefix}priority`,
        `<select id="${prefix}priority"><option value="">${S.form.select}</option>${selectOptions(
          S.priorities.map(x => ({ value: x, label: t(x) })),
          record.priority || '',
        )}</select>`,
      ) +
      field(
        S.labels.recommendedBy,
        `${prefix}recommendedBy`,
        `<input id="${prefix}recommendedBy" value="${esc(record.recommendedBy || '')}">`,
      ) +
      field(
        S.labels.notes,
        `${prefix}notes`,
        `<textarea id="${prefix}notes" rows="2">${esc(record.notes || '')}</textarea>`,
        true,
      )
    );
  }
  function toggleFirstReading() {
    const show = $('#firstReading').value === 'yes';
    document.querySelectorAll('#form-fields [id^="first-"]').forEach(el => {
      const box = el.closest('.field,.section-title');
      if (box) box.hidden = !show;
    });
    if (show) updateReadingFields($('#first-status').value, 'first-');
  }
  function updateReadingFields(status, prefix) {
    const allowYear = ['Read', 'Abandoned'].includes(status),
      allowGrade = allowYear,
      allowPriority = status === 'Want to read';
    const set = (suffix, visible) => {
      const el = $(`#${prefix}${suffix}`);
      const box = el?.closest('.field');
      if (box) box.hidden = !visible;
    };
    set('yearRead', allowYear);
    set('grade', allowGrade);
    set('priority', allowPriority);
  }
  // Confirma a mudança antes de apagar o ano ou a nota preenchidos.
  function onStatusChange(select, prefix) {
    const next = select.value,
      previous = select.dataset.previousStatus || 'Want to read';
    const year = $(`#${prefix}yearRead`),
      grade = $(`#${prefix}grade`),
      priority = $(`#${prefix}priority`);
    if (!['Read', 'Abandoned'].includes(next) && ((year && year.value) || (grade && grade.value))) {
      if (!confirm(S.messages.clearReadingFields)) {
        select.value = previous;
        return;
      }
      if (year) year.value = '';
      if (grade) grade.value = '';
    }
    if (previous === 'Want to read' && next !== 'Want to read' && priority) priority.value = '';
    select.dataset.previousStatus = next;
    updateReadingFields(next, prefix);
  }
  function readForm(kind) {
    const get = id => $('#' + id)?.value ?? '';
    const selected = id => Array.from(document.querySelectorAll(
      `[data-field="${id}"] .choice input:checked`,
    ), input => Number(input.value));
    if (kind === 'author')
      return {
        name: get('name').trim(),
        countryId: get('countryId') ? Number(get('countryId')) : null,
        birthDate: get('birthDate') || null,
        deathDate: get('deathDate') || null,
      };
    if (kind === 'book') {
      const names = (id, separator) => get(id).split(separator).map(name => name.trim()).filter(Boolean);
      return {
        title: get('title').trim(),
        authorIds: selected('authorIds'),
        publicationYear: get('publicationYear') === '' ? null : Number(get('publicationYear')),
        form: get('form') || null,
        mode: get('mode') || null,
        content: get('content') || null,
        themeIds: selected('themeIds'),
        newAuthors: names('newAuthors', '\n'),
        newThemes: names('newThemes', ','),
      };
    }
    const p = kind === 'first-reading' ? 'first-' : '';
    return {
      bookId: Number(get('bookId')),
      status: get(p + 'status'),
      yearRead: get(p + 'yearRead') === '' ? null : Number(get(p + 'yearRead')),
      grade: get(p + 'grade') === '' ? null : Number(get(p + 'grade')),
      priority: get(p + 'priority') || null,
      recommendedBy: get(p + 'recommendedBy').trim() || null,
      notes: get(p + 'notes').trim() || null,
    };
  }
  function showErrors(errors) {
    document.querySelectorAll('[data-error]').forEach(el => (el.textContent = ''));
    document.querySelectorAll('.field').forEach(el => el.classList.remove('invalid'));
    for (const [key, msg] of Object.entries(errors)) {
      const hint = $(`[data-error="${CSS.escape(key)}"]`);
      if (hint) {
        hint.textContent = translateError(msg);
        hint.closest('.field').classList.add('invalid');
      }
    }
  }
  // Associa cada erro da API ao campo correspondente, inclusive na primeira leitura.
  function showStoreError(error) {
    if ([400, 409].includes(error.status) && error.errors?.length) {
      const fieldErrors = {};
      const unmapped = [];
      for (const item of error.errors) {
        const field = item.field.replace(/^firstReading\./, 'first-').replace(/\[.*$/, '');
        const hint = $(`[data-error="${CSS.escape(field)}"]`);
        if (hint && !hint.closest('.field').hidden) fieldErrors[field] = item.message;
        else unmapped.push(item.message);
      }
      showErrors(fieldErrors);
      if (unmapped.length) alert(unmapped.map(translateError).join('\n'));
    } else {
      alert(translateError(error.message));
    }
  }
  async function submitForm(event) {
    event.preventDefault();
    const form = $('#editor-form'),
      kind = form.dataset.kind,
      id = Number(form.dataset.id) || null;
    const saveButton = $('button[type="submit"]', form);
    if (saveButton.disabled) return;
    const value = readForm(kind);
    if (id) value.id = id;
    let errors = V.validate(kind, value, db);
    if (kind === 'book' && !id && $('#firstReading').value === 'yes') {
      const { bookId, ...firstReading } = readForm('first-reading');
      const candidate = { ...value, id: -1 };
      const readingErrors = V.validate('reading', { ...firstReading, bookId: candidate.id }, {
        ...db,
        books: [...db.books, candidate],
      });
      errors = {
        ...errors,
        ...Object.fromEntries(
          Object.entries(readingErrors).map(([key, msg]) => [`first-${key}`, msg]),
        ),
      };
      // Anexa a primeira leitura à mesma requisição que salva o livro.
      value.firstReading = firstReading;
    }
    for (const input of form.querySelectorAll('input:invalid')) {
      if (input.validity.badInput && !input.closest('.field').hidden) {
        errors[input.id] = S.messages.invalidNumber;
      }
    }
    showErrors(errors);
    if (Object.keys(errors).length) {
      return;
    }
    saveButton.disabled = true;
    try {
      const collection = kind === 'author' ? 'authors' : kind === 'book' ? 'books' : 'readings';
      await App.Store.saveRecord(collection, value);
      $('#editor').close();
      await refresh();
      notify(S.messages.saved);
    } catch (error) {
      showStoreError(error);
    } finally {
      saveButton.disabled = false;
    }
  }
  async function handleAction(event) {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const id = Number(button.dataset.id),
      action = button.dataset.action;
    if (action === 'edit-author')
      openForm(
        'author',
        db.authors.find(x => x.id === id),
      );
    if (action === 'edit-book')
      openForm(
        'book',
        db.books.find(x => x.id === id),
      );
    if (action === 'edit-reading')
      openForm(
        'reading',
        db.readings.find(x => x.id === id),
      );
    if (action === 'add-book-reading') openForm('reading', {}, { bookId: id });
    if (action === 'delete-author') {
      const author = db.authors.find(x => x.id === id);
      if (!confirm(S.messages.deleteAuthor.replace('{name}', author.name))) return;
      try {
        await App.Store.deleteRecord('authors', id);
        await refresh();
        notify(S.messages.deleted);
      } catch (error) {
        alert(translateError(error.message));
      }
    }
    if (action === 'delete-book') {
      try {
        const readings = await App.Store.getBookReadings(id);
        if (!confirm(S.messages.deleteBook.replace('{count}', readings.length))) return;
        await App.Store.deleteRecord('books', id);
        await refresh();
        notify(S.messages.deleted);
      } catch (error) {
        alert(translateError(error.message));
      }
    }
    if (action === 'delete-reading') {
      if (!confirm(S.messages.deleteReading)) return;
      try {
        await App.Store.deleteRecord('readings', id);
        await refresh();
        notify(S.messages.deleted);
      } catch (error) {
        alert(translateError(error.message));
      }
    }
  }
  function switchPage(page) {
    activePage = page;
    document
      .querySelectorAll('.page')
      .forEach(el => el.classList.toggle('active', el.id === `page-${page}`));
    document
      .querySelectorAll('.nav-button')
      .forEach(el => el.classList.toggle('active', el.dataset.page === page));
    const input = $('#global-search');
    const searchText = t(App.Strings.table.search.replace('{page}', page));
    input.placeholder = searchText;
    input.setAttribute('aria-label', searchText.replace('…', ''));
  }
  async function resetData() {
    if (!confirm(S.messages.resetConfirm)) return;
    const button = $('#reset-data');
    button.disabled = true;
    try {
      db = await App.Store.reset();
      pages = { readings: 1, books: 1, authors: 1 };
      for (const page of ['books', 'authors']) App.CatalogFilters.clear(page);
      App.CatalogFilters.refresh(db);
      render();
      notify(S.messages.reset);
    } catch (error) {
      alert(translateError(error.message));
    } finally {
      button.disabled = false;
    }
  }
  function bind() {
    document.addEventListener('click', handleAction);
    $('#language-picker').addEventListener('click', event => {
      const button = event.target.closest('[data-language]');
      if (!button) return;
      App.Locale.set(button.dataset.language);
      $('#language-picker').open = false;
      $('#language-flag').focus();
      switchPage(activePage);
      App.CatalogFilters.refresh(db);
      render();
    });
    for (const filters of document.querySelectorAll('[data-filters]')) {
      const page = filters.dataset.filters;
      const apply = () => {
        pages[page] = 1;
        render();
      };
      filters.addEventListener('change', apply);
      filters.addEventListener('click', event => {
        if (!event.target.closest('[data-clear-filters]')) return;
        App.CatalogFilters.clear(page);
        apply();
      });
    }
    for (const [id, key] of [
      ['reading-pager', 'readings'],
      ['book-pager', 'books'],
      ['author-pager', 'authors'],
    ]) {
      const pager = $(`#${id}`);
      pager.addEventListener('click', event => {
        const button = event.target.closest('button[data-page]');
        if (!button || button.disabled) return;
        const next = Number(button.dataset.page);
        if (!Number.isInteger(next) || next < 1) return;
        pages[key] = next;
        render();
      });
    }
    $('#global-search').addEventListener('input', event => {
      searchQuery = event.target.value;
      pages = { readings: 1, books: 1, authors: 1 };
      render();
    });
    document
      .querySelectorAll('.nav-button')
      .forEach(b => b.addEventListener('click', () => switchPage(b.dataset.page)));
    $('#add-author').addEventListener('click', () => openForm('author'));
    $('#add-book').addEventListener('click', () => openForm('book'));
    $('#add-reading').addEventListener('click', () => openForm('reading'));
    $('#reset-data').addEventListener('click', resetData);
    $('#editor-form').addEventListener('submit', submitForm);
    $('#cancel-editor').addEventListener('click', () => $('#editor').close());
    $('#close-editor').addEventListener('click', () => $('#editor').close());
    $('#form-fields').addEventListener('change', e => {
      if (e.target.id === 'firstReading') toggleFirstReading();
      if (e.target.id === 'status') onStatusChange(e.target, '');
      if (e.target.id === 'first-status') onStatusChange(e.target, 'first-');
    });
    $('#form-fields').addEventListener('input', event => {
      if (!event.target.matches('[data-choice-search]')) return;
      const list = event.target.nextElementSibling;
      const query = searchKey(event.target.value);
      let hasMatch = false;
      for (const choice of list.querySelectorAll('.choice')) {
        choice.hidden = !searchKey(choice.textContent).includes(query);
        if (!choice.hidden) hasMatch = true;
      }
      $('.choice-empty', list).hidden = hasMatch;
    });
    $('#form-fields').addEventListener('keydown', event => {
      if (event.key === 'Enter' && event.target.matches('[data-choice-search]')) {
        event.preventDefault();
      }
    });
    document.querySelectorAll('.sort').forEach(b =>
      b.addEventListener('click', () => {
        if (sortKey === b.dataset.sort) sortDirection *= -1;
        else {
          sortKey = b.dataset.sort;
          sortDirection = sortKey === 'yearRead' ? -1 : 1;
        }
        App.Render.readings(db, sortKey, sortDirection, searchQuery, pages.readings);
      }),
    );
  }
  async function init() {
    App.Locale.apply();
    switchPage(activePage);
    db = await App.Store.getAll();
    App.CatalogFilters.refresh(db);
    bind();
    render();
  }
  return { init };
})();
document.addEventListener('DOMContentLoaded', () =>
  App.Main.init().catch(error => {
    console.error(error);
    const n = document.querySelector('#notice');
    n.textContent = App.Locale.strings.messages.startError.replace('{error}', App.Locale.error(error.message));
    n.classList.add('show');
  }),
);
 
