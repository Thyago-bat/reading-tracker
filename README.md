# Reading Tracker

Delivery 2 of the UNIFAL-MG Web Development assignment. The app manages a book catalog, an author index, and a reading log. Each book can have several readings. The interface also includes search, pagination, and the Delivery 1 dashboard charts.

Books and authors are listed alphabetically. The book filters combine author, publication year, form, fiction or non-fiction, and theme. The author filters combine nationality, birth year, and death year. The book form has searchable author and theme lists, and selections are kept while searching.

The flag in the header switches between English (US) and Português (Brasil). English is the default. The browser saves only the language preference locally. Book titles, author names, and stored API values keep their original spelling.

## Run locally

Use JDK **21 or newer**. Verified with Java **21.0.11**, Spring Boot **4.0.6**, and Maven **3.9.12** via the Maven Wrapper. The first run downloads Maven and the project dependencies.

1. Open a terminal in the repository root.
2. Start the application with the command for your platform.

   Windows PowerShell:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   Linux or macOS:

   ```sh
   ./mvnw spring-boot:run
   ```

3. Open [Reading Tracker](http://localhost:8080).

Run the integration tests with `./mvnw test` or `.\mvnw.cmd test` on Windows. Tests run the REST API on dynamically assigned ports and create separate temporary H2 files.

## Implementation

- `back-end/src/main/java` contains the Java application. Controllers handle HTTP and JSON errors, services enforce rules and manage transactions, and JPA repositories access the database. The model package contains the entities and API record shapes.
- `front-end/` contains the vanilla HTML, CSS, and JavaScript. Maven copies these files into the classpath's `static/` directory during the build. Spring Boot serves the interface and API from the same origin. All browser data access uses relative URLs through `front-end/js/store.js`.
- H2 stores application data in `data/readingtracker.mv.db`. Startup imports `back-end/src/main/resources/seed.json` into an empty database. It contains 27 countries, 101 authors, 135 themes, 143 books, and 143 readings.
- **Reset data** asks for confirmation and replaces the database contents with the seed in one transaction. H2 assigns new IDs and the importer remaps all relationships. Use IDs returned by the API in subsequent requests.

## Requirement checklist

| ID | Status | Scope |
|---|---|---|
| FR-01 | Implemented | Author CRUD and linked-author deletion conflict listing the book titles |
| FR-02 | Implemented | Book CRUD, existing author and theme selection, and in-form creation of authors and themes |
| FR-03 | Implemented | Reading CRUD and rereads, optional first reading in the same save, and confirmed book deletion with a reading count and transactional cascade |
| FR-04 | Implemented | Five statuses, required year for Read, confirmation before clearing year and grade, and priority cleared on leaving Want to read |
| FR-05 | Implemented | Five sortable columns, missing values shown as `-` and sorted last, default year descending then ID ascending |
| FR-06 | Implemented | Server validation, field messages, and conflict messages |
| FR-07 | Implemented | Initial seed, file persistence across restarts, and confirmed transactional reset |
| FR-08 | Partial | Search across the readings, books, and authors screens, with combined filters on the books and authors screens |
| FR-12 | Partial, carried over | Dashboard totals and average grade |
| FR-13 | Partial, carried over | Reading status and grade-range charts |

## REST API

| Method | Path | Purpose | Success |
|---|---|---|---|
| GET | `/api/authors` | List authors | 200 |
| POST | `/api/authors` | Create an author | 201 |
| GET, PUT, DELETE | `/api/authors/{id}` | Get, update, or delete an author | 200, 200, 204 |
| GET | `/api/books` | List books | 200 |
| POST | `/api/books` | Create a book, optionally with new authors, new themes, and a first reading | 201 |
| GET, PUT, DELETE | `/api/books/{id}` | Get or update a book, or delete it with its readings | 200, 200, 204 |
| GET, POST | `/api/books/{id}/readings` | List or create readings for a book | 200, 201 |
| GET | `/api/readings` | List all readings in default log order | 200 |
| PUT, DELETE | `/api/readings/{id}` | Update or delete a reading | 200, 204 |
| GET, POST | `/api/themes` | List themes or create one | 200, 201 |
| GET | `/api/countries` | List the fixed countries | 200 |
| POST | `/api/reset` | Replace all data with the seed | 204 |

Send JSON bodies with `Content-Type: application/json`. Create requests use database-generated IDs. The IDs below illustrate responses from one database.

### Create an author

`POST /api/authors`

```json
{"name":"Example Author","countryId":null,"birthDate":"1980-04-12","deathDate":null}
```

`201 Created`

```json
{"id":102,"name":"Example Author","countryId":null,"birthDate":"1980-04-12","deathDate":null}
```

### Create a book and its first reading

`POST /api/books`

```json
{
  "title":"Example Book",
  "authorIds":[102],
  "publicationYear":2015,
  "form":"Novel",
  "mode":"Prose",
  "content":"Fiction",
  "themeIds":[],
  "newThemes":["Coastal Towns"],
  "firstReading":{"status":"Want to read","priority":"Medium","recommendedBy":"A friend"}
}
```

`201 Created`

```json
{
  "id":144,"title":"Example Book","authorIds":[102],"publicationYear":2015,
  "form":"Novel","mode":"Prose","content":"Fiction","themeIds":[136]
}
```

`newAuthors` and `newThemes` accept optional arrays of names for book creation and updates. In the form, enter one new author per line and separate new themes with commas. Existing names are matched case-insensitively. New authors start with a name and can be completed on the Authors screen. `firstReading` is optional on creation. Its book is assigned by the server. The book, new authors and themes, and reading are committed together. The response contains the book, and `GET /api/books/144/readings` returns the first reading.

### Add another reading

`POST /api/books/144/readings`

```json
{"status":"Read","yearRead":2025,"grade":8.5,"notes":"Finished on vacation."}
```

`201 Created`

```json
{
  "id":145,"bookId":144,"status":"Read","yearRead":2025,"grade":8.5,
  "recommendedBy":null,"priority":null,"notes":"Finished on vacation."
}
```

An invalid request returns `400`. A missing resource returns `404`. A blocked author deletion or a duplicate author or theme name returns `409`. The error shape is shared, with an empty `errors` array for `404` and `409`.

```json
{
  "status":400,
  "message":"Validation failed",
  "errors":[{"field":"yearRead","message":"Year read is required when status is Read."}]
}
```

## Team members

| Name | Student ID | GitHub |
|---|---|---|
| Thyago Pereira de Carvalho | 2024.1.08.039 | [Thyago-bat](https://github.com/Thyago-bat) |
| Wagner Donizete Gonçalves | 2019.1.08.047 | [Wagner2196](https://github.com/Wagner2196) |
| Gustavo Andrade Moreira de Assis | 2024.1.08.012 | [GustavoM-Andrade](https://github.com/GustavoM-Andrade) |
| Gabriel Ramirez Cardoso Rodrigues | 2024.1.08.033 | [Gabrielrzdev](https://github.com/Gabrielrzdev) |
| Bartholomeu Vitor Neto | 2024.1.08.043 | [BartholomeuVitor](https://github.com/BartholomeuVitor) |

## AI usage

| Tool | Delivery | Use and affected parts |
|---|---|---|
| OpenAI Codex | 1 | Assisted with the front end and README. |
| Claude | 1 | Drafted and reviewed the README. Updated the browser store error format and deletion rules. Helped with formatting, author editing, sorting, and centralized UI text. |
| OpenAI Codex | 2 | Used to interpret requirements, implement the Spring Boot API and persistence, integrate the existing front end, write and run checks, and draft the README and recording outline. Affected the Maven setup, `back-end/`, `front-end/`, and the submission documentation. |

## Video and submission

[![Watch the Delivery 2 demonstration on YouTube](https://i.ytimg.com/vi/KNRwCEVxfVo/hqdefault.jpg)](https://www.youtube.com/watch?v=KNRwCEVxfVo)

[Watch the Delivery 2 demonstration on YouTube](https://www.youtube.com/watch?v=KNRwCEVxfVo).

The team must record and upload the video with access via its link, add the link here, agree on a self-assessment from 0.0 to 5.0, publish the repository and tag, and send the submission email by **December 11, 2026, 23:59 Brasília time**.

```sh
git tag delivery-2
git push origin delivery-2
```

Tag the reviewed commit selected for grading. One team member sends the public repository link, video link, and self-assessment to `pagliares@bcc.unifal-mg.edu.br` with the subject `Reading Tracker – Delivery 2 – [student names]` and copies the other members.
