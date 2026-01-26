## Motivation

The aim of this project is to (eventually) implement an HTML5 parser in FS2. The underlying motivation is mainly to
build something non-trivial using FS2 and learn more about the pull mechanics / internal streaming implementation. This
also includes getting creative in designing a finite state machine using functional principles.

## Design

The HTML5 spec defines 80 different states, each performing a distinct transformation on the incoming stream.

## Tests

The build generates the main html5 spec tests from
the [html5-lib test suite spec](https://github.com/html5lib/html5lib-tests),
using [Html5LibTestsGenerator](project/Html5LibTestsGenerator.scala), so it requires a live internet connection in order
to build it for the first time.

## TODO List

* Choose a name
* Include XML violation tests.
* Synchronise entities.json? https://html.spec.whatwg.org/entities.json
* Use mouse
* Handle None result with error
* Replace EOF with end signal
* Explore better state logging
