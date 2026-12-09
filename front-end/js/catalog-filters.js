window.App = window.App || {};

App.CatalogFilters = (function () {
  'use strict';

  const { compare, text } = App.Locale;
  const dateYear = date => date?.slice(0, -6) ?? null;

  function section(page) {
    return document.querySelector(`[data-filters="${page}"]`);
  }

  function values(page) {
    return Object.fromEntries(
      Array.from(section(page).querySelectorAll('select'), select => [select.name, select.value]),
    );
  }

  function names(records, label = value => value) {
    return records.map(record => [record.id, label(record.name)])
      .sort((a, b) => compare(a[1], b[1]));
  }

  function years(list) {
    return [...new Set(list.filter(year => year != null))]
      .sort((a, b) => Number(b) - Number(a)).map(year => [year, year]);
  }

  function controlled(list) {
    return list.map(value => [value, text(value)]).sort((a, b) => compare(a[1], b[1]));
  }

  function build(page, fields) {
    const previous = values(page);
    const controls = fields.map(([name, label, options]) => {
      const wrapper = document.createElement('label');
      wrapper.className = 'field';
      wrapper.textContent = text(label);
      const select = document.createElement('select');
      select.name = name;
      select.add(new Option(text('All'), ''));
      for (const [value, display] of options) select.add(new Option(display, value));
      select.value = previous[name] ?? '';
      if (select.selectedIndex < 0) select.value = '';
      wrapper.append(select);
      return wrapper;
    });
    const clear = document.createElement('button');
    clear.className = 'button filter-clear';
    clear.type = 'button';
    clear.dataset.clearFilters = page;
    clear.textContent = text('Clear filters');
    section(page).replaceChildren(...controls, clear);
  }

  function refresh(db) {
    build('books', [
      ['authorId', 'Author', names(db.authors)],
      ['publicationYear', 'Publication year', years(db.books.map(book => book.publicationYear))],
      ['form', 'Form', controlled(App.Strings.forms)],
      ['content', 'Content', controlled(App.Strings.contents)],
      ['themeId', 'Themes', names(db.themes)],
    ]);
    build('authors', [
      ['countryId', 'Nationality', names(db.countries, text)],
      ['birthYear', 'Birth year', years(db.authors.map(author => dateYear(author.birthDate)))],
      ['deathYear', 'Death year', years(db.authors.map(author => dateYear(author.deathDate)))],
    ]);
  }

  function clear(page) {
    section(page).querySelectorAll('select').forEach(select => { select.value = ''; });
  }

  function books(records) {
    const filter = values('books');
    return records.filter(book =>
      (!filter.authorId || book.authorIds?.includes(Number(filter.authorId))) &&
      (!filter.publicationYear || String(book.publicationYear) === filter.publicationYear) &&
      (!filter.form || book.form === filter.form) &&
      (!filter.content || book.content === filter.content) &&
      (!filter.themeId || book.themeIds?.includes(Number(filter.themeId))),
    );
  }

  function authors(records) {
    const filter = values('authors');
    return records.filter(author =>
      (!filter.countryId || String(author.countryId) === filter.countryId) &&
      (!filter.birthYear || dateYear(author.birthDate) === filter.birthYear) &&
      (!filter.deathYear || dateYear(author.deathDate) === filter.deathYear),
    );
  }

  return { refresh, clear, books, authors };
})();
