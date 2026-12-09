window.App = window.App || {};

App.Locale = (function () {
  'use strict';

  const portuguese = {
    'Main navigation': 'Navegação principal', Language: 'Idioma',
    'Reading log': 'Diário de leitura', Books: 'Livros', Authors: 'Autores',
    'Reset data': 'Restaurar dados', 'YOUR READING HISTORY': 'SEU HISTÓRICO DE LEITURA',
    'Every reading, including books you plan to read.': 'Todas as leituras, incluindo os livros que você pretende ler.',
    'Reading insights': 'Resumo das leituras', 'AT A GLANCE': 'VISÃO GERAL',
    'Reading mix': 'Status das leituras', 'YOUR SCORES': 'SUAS NOTAS',
    'Rating snapshot': 'Distribuição das notas', 'Reading pages': 'Páginas de leituras',
    'YOUR CATALOG': 'SEU CATÁLOGO', 'Works, authors, publication details and themes.': 'Obras, autores, dados de publicação e temas.',
    'Book pages': 'Páginas de livros', 'PEOPLE BEHIND THE BOOKS': 'QUEM ESCREVEU OS LIVROS',
    'Author records use a fixed list of countries from the seed data.': 'Os cadastros de autores usam a lista de países da base inicial.',
    'Author pages': 'Páginas de autores', Close: 'Fechar', Cancel: 'Cancelar', Save: 'Salvar',
    Title: 'Título', Status: 'Status', 'Year read': 'Ano da leitura', Grade: 'Nota',
    Actions: 'Ações', Year: 'Ano', Form: 'Forma', Themes: 'Temas', Content: 'Conteúdo',
    Name: 'Nome', Nationality: 'Nacionalidade', Birth: 'Nascimento', Death: 'Falecimento',
    Author: 'Autor', Book: 'Livro', Reading: 'Em leitura', 'Reading record': 'Leitura',
    'Add author': 'Adicionar autor', 'Edit author': 'Editar autor',
    'Add book': 'Adicionar livro', 'Edit book': 'Editar livro',
    'Add reading': 'Adicionar leitura', 'Edit reading': 'Editar leitura',
    'Name *': 'Nome *', 'Title *': 'Título *', 'Book *': 'Livro *', 'Status *': 'Status *',
    'Birth date': 'Data de nascimento', 'Death date': 'Data de falecimento',
    'Original publication year': 'Ano da publicação original', 'Publication year': 'Ano de publicação',
    'Birth year': 'Ano de nascimento', 'Death year': 'Ano de falecimento',
    'Mode of expression': 'Modo de expressão',
    'Create author(s), one name per line': 'Criar autores, um nome por linha',
    'Create theme(s), comma separated': 'Criar temas, separados por vírgula',
    'Create a first reading': 'Criar uma primeira leitura', Priority: 'Prioridade',
    'Recommended by': 'Recomendado por', Notes: 'Observações', '— Select —': '— Selecione —',
    Yes: 'Sim', No: 'Não', 'Negative years mean BC': 'Anos negativos representam a.C.',
    'e.g. Jane Doe': 'Ex.: Maria Silva', 'e.g. Memory, Family': 'Ex.: Memória, Família',
    'Optional first reading': 'Primeira leitura opcional',
    'First reading details': 'Detalhes da primeira leitura', 'Reading details': 'Detalhes da leitura',
    Edit: 'Editar', Delete: 'Excluir', 'No matching records': 'Nenhum registro encontrado',
    'No matching readings.': 'Nenhuma leitura encontrada.', 'No matching books.': 'Nenhum livro encontrado.',
    'No matching authors.': 'Nenhum autor encontrado.', 'Showing {start}–{end} of {total}': 'Mostrando {start}–{end} de {total}',
    'Page {page} of {pages}': 'Página {page} de {pages}', 'Previous page': 'Página anterior', 'Next page': 'Próxima página',
    'Search readings…': 'Pesquisar leituras…', 'Search books…': 'Pesquisar livros…',
    'Search authors…': 'Pesquisar autores…', 'Search themes…': 'Pesquisar temas…',
    'No matching options': 'Nenhuma opção encontrada', 'All': 'Todos', 'Clear filters': 'Limpar filtros',
    'Book filters': 'Filtros de livros', 'Author filters': 'Filtros de autores',
    'in your catalog': 'no catálogo', 'in your index': 'no índice', Readings: 'Leituras',
    'logged in total': 'registradas no total', 'Average grade': 'Nota média',
    '{count} rated readings': '{count} leituras com nota', '/ 10 average': '/ 10 de média',
    'Reading status distribution': 'Distribuição dos status de leitura',
    'Want to read': 'Quero ler', Paused: 'Pausado', Read: 'Lido', Abandoned: 'Abandonado',
    Novel: 'Romance', Novella: 'Novela', 'Short Story': 'Conto', 'Short Story Collection': 'Coletânea de contos',
    Play: 'Peça teatral', Essay: 'Ensaio', Treatise: 'Tratado', Diary: 'Diário', 'Graphic Novel': 'Romance gráfico',
    Prose: 'Prosa', Drama: 'Drama', Poetry: 'Poesia', 'Sequential Art': 'Arte sequencial',
    Fiction: 'Ficção', 'Non-fiction': 'Não ficção', Low: 'Baixa', Medium: 'Média', High: 'Alta',
    Russia: 'Rússia', France: 'França', Brazil: 'Brasil', Switzerland: 'Suíça',
    'United States': 'Estados Unidos', 'United Kingdom': 'Reino Unido', Ireland: 'Irlanda',
    Hungary: 'Hungria', Spain: 'Espanha', Italy: 'Itália', Germany: 'Alemanha', Mexico: 'México',
    Austria: 'Áustria', Romania: 'Romênia', Canada: 'Canadá', Colombia: 'Colômbia',
    'South Korea': 'Coreia do Sul', Norway: 'Noruega', 'Czech Republic': 'República Tcheca',
    Greece: 'Grécia', Poland: 'Polônia',
    'Record saved.': 'Registro salvo.', 'Record deleted.': 'Registro excluído.',
    'Seed data restored.': 'Dados iniciais restaurados.', 'Delete author “{name}”?': 'Excluir o autor “{name}”?',
    'Delete this book and its {count} reading(s)?': 'Excluir este livro e suas {count} leitura(s)?',
    'Delete this reading?': 'Excluir esta leitura?',
    'Delete all changes and restore the instructor seed data?': 'Excluir todas as alterações e restaurar os dados iniciais?',
    'Changing status clears year read and grade. Continue?': 'Mudar o status apaga o ano da leitura e a nota. Continuar?',
    'A year read is required when status is Read.': 'Informe o ano da leitura quando o status for Lido.',
    'Year read is required when status is Read.': 'Informe o ano da leitura quando o status for Lido.',
    'Enter a valid number.': 'Informe um número válido.',
    'Author names can have up to 255 characters.': 'Os nomes de autores podem ter até 255 caracteres.',
    'Theme names can have up to 255 characters.': 'Os nomes de temas podem ter até 255 caracteres.',
    'The request failed (HTTP {status}).': 'A requisição falhou (HTTP {status}).',
    'Could not start the app: {error} Check that the Reading Tracker server is running.': 'Não foi possível iniciar o aplicativo: {error} Verifique se o servidor do Reading Tracker está em execução.',
    'Name is required.': 'Informe o nome.', 'Title is required.': 'Informe o título.',
    'An author with this name already exists.': 'Já existe um autor com esse nome.',
    'A theme with this name already exists.': 'Já existe um tema com esse nome.',
    'Birth date cannot be in the future.': 'A data de nascimento não pode estar no futuro.',
    'Death date must be after birth date.': 'A data de falecimento deve ser posterior à data de nascimento.',
    'Choose a country from the list.': 'Escolha um país da lista.',
    'Year 0 does not exist.': 'O ano zero não existe.',
    'Choose existing authors.': 'Escolha autores existentes.', 'Choose existing themes.': 'Escolha temas existentes.',
    'Choose existing records.': 'Escolha registros existentes.',
    'Choose an allowed value.': 'Escolha um valor permitido.', 'Choose a book.': 'Escolha um livro.',
    'Choose a valid status.': 'Escolha um status válido.', 'Choose an allowed priority.': 'Escolha uma prioridade válida.',
    'Choose a year up to the current year, excluding year 0.': 'Escolha um ano até o ano atual, exceto o ano zero.',
    'Year read cannot be earlier than publication year.': 'O ano da leitura não pode ser anterior ao ano de publicação.',
    'Publication year cannot be later than an existing reading.': 'O ano de publicação não pode ser posterior ao ano de uma leitura existente.',
    'Year read is allowed only for Read or Abandoned.': 'Informe o ano apenas para leituras com status Lido ou Abandonado.',
    'Grade is allowed only for Read or Abandoned.': 'Informe nota apenas para leituras com status Lido ou Abandonado.',
    'Grade must be from 0 to 10 in steps of 0.5.': 'A nota deve ir de 0 a 10, em intervalos de 0,5.',
    'Priority is allowed only for Want to read.': 'Informe a prioridade apenas para o status Quero ler.',
    'Validation failed': 'Falha na validação', 'Invalid value or format.': 'Valor ou formato inválido.',
    'Failed to fetch': 'Não foi possível acessar o servidor.',
    'Book not found.': 'Livro não encontrado.', 'Author not found.': 'Autor não encontrado.',
    'Reading not found.': 'Leitura não encontrada.',
    'This change conflicts with existing records.': 'Esta alteração entra em conflito com os registros existentes.',
    'A first reading is only available for a new book.': 'A primeira leitura só pode ser adicionada no cadastro de um livro novo.',
    'Book must match the requested book.': 'O livro deve corresponder ao livro da requisição.',
    'must not be blank': 'Preencha este campo.', 'size must be between 0 and 255': 'Use até 255 caracteres.',
  };

  let language = 'en-US';
  try {
    if (localStorage.getItem('reading-tracker:language') === 'pt-BR') language = 'pt-BR';
  } catch {
    // Language changes still work when browser storage is unavailable.
  }

  function text(value) {
    return language === 'pt-BR' && Object.hasOwn(portuguese, value) ? portuguese[value] : value;
  }

  // Keep the original controlled values for requests and translate only their labels.
  const strings = Object.fromEntries(Object.entries(App.Strings).map(([key, group]) => {
    if (Array.isArray(group)) return [key, group];
    const translated = {};
    for (const [name, value] of Object.entries(group)) {
      Object.defineProperty(translated, name, { get: () => text(value) });
    }
    return [key, translated];
  }));

  function error(message) {
    if (language !== 'pt-BR') return message;
    const linked = /^Author is linked to (\d+) book\(s\): (.*)$/s.exec(message);
    if (linked) return `Autor vinculado a ${linked[1]} livro(s): ${linked[2]}`;
    const year = /^(.+) must be a whole year up to (\d+) \(excluding year 0\)\.$/.exec(message);
    if (year) return `${text(year[1])} deve ser um ano inteiro até ${year[2]}, exceto o ano zero.`;
    const request = /^The request failed \(HTTP (\d+)\)\.$/.exec(message);
    if (request) return text(App.Strings.messages.requestError).replace('{status}', request[1]);
    return text(message);
  }

  function apply() {
    document.documentElement.lang = language;
    for (const element of document.querySelectorAll('[data-i18n]')) {
      element.textContent = text(element.dataset.i18n);
    }
    for (const element of document.querySelectorAll('[data-i18n-aria]')) {
      element.setAttribute('aria-label', text(element.dataset.i18nAria));
    }
    document.querySelector('#language-flag .flag').dataset.flag = language;
    for (const button of document.querySelectorAll('[data-language]')) {
      button.setAttribute('aria-pressed', String(button.dataset.language === language));
    }
  }

  function set(value) {
    language = value === 'pt-BR' ? 'pt-BR' : 'en-US';
    try {
      localStorage.setItem('reading-tracker:language', language);
    } catch {
      // The current page already uses the selected language.
    }
    apply();
  }

  const collator = new Intl.Collator('pt-BR', { sensitivity: 'base', numeric: true });
  const compare = (a, b) => collator.compare(a, b);
  const searchKey = value => String(value ?? '').normalize('NFD').replace(/\p{Mark}/gu, '').toLowerCase().trim();
  return { strings, text, error, apply, set, compare, searchKey };
})();
