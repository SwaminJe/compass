# Frontend

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 20.3.22.

## Development server

To start a local development server, run:

```bash
ng serve
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Karma](https://karma-runner.github.io) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.

## Theme & Colors

All theme colors are defined as CSS variables in `src/styles/variables.css`.

| Variable                   | Usage                           |
| -------------------------- | ------------------------------- |
| `--color-primary`          | Main navy color, buttons        |
| `--color-primary-light`    | Header background               |
| `--color-primary-hover`    | Button hover state              |
| `--color-surface`          | White backgrounds               |
| `--color-surface-subtle`   | Form backgrounds                |
| `--color-border`           | Borders and dividers            |
| `--color-text`             | Main text                       |
| `--color-text-muted`       | Secondary text                  |
| `--color-text-placeholder` | Input placeholders              |
| `--color-text-light`       | Text on dark backgrounds        |
| `--color-icon-muted`       | Icon color on light backgrounds |
| `--color-error`            | Error messages                  |
| `--radius-sm`              | Small border radius             |
| `--radius-md`              | Medium border radius            |
| `--radius-lg`              | Large border radius             |
| `--radius-full`            | Pill/full border radius         |

Never use hardcoded color values in component CSS files. Always use these variables.
