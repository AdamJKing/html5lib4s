package uk.co.bumblebyte.html5libtests

import cats.effect.IO
import fs2.data.json
import fs2.data.json.circe.*
import fs2.data.json.jsonpath.filter as jpathFilter
import fs2.data.json.jsonpath.literals.jsonpath
import fs2.data.text.utf8.byteStreamCharLike
import fs2.{Pipe, Stream}
import munit.CatsEffectSuite
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Tokenizer
import uk.co.bumblebyte.html5libtests.model.TestCase

abstract class Html5LibTestSuite(testFile: String) extends CatsEffectSuite:

  given Logger[IO] = Slf4jLogger.getLogger[IO]

  fs2
    .io
    .readClassLoaderResource[IO](testFile)
    .through(unpackTestCases)
    .compile
    .toList
    .unsafeRunSync()
    .ensuring(_.nonEmpty)
    .foreach: testCase =>
      test(s"${testCase.description}"):
        for result <- fs2
            .Stream
            .emit(testCase.input)
            .through(fs2.text.utf8.encode[IO])
            .through(Tokenizer.tokenize[IO])
            .compile
            .toList
        yield 
          val (errors, tokens) = result.partitionMap(identity)
          assertEquals(tokens, testCase.output, clue(testCase))
          assertEquals(errors, testCase.errors, clue(testCase))

  private def unpackTestCases: Pipe[IO, Byte, TestCase] =
    val flattenTests = jpathFilter[IO].deserialize[TestCase](jsonpath"$$.tests[*]", deterministic = false, maxNest = 0)

    json.tokens.andThen(flattenTests)
