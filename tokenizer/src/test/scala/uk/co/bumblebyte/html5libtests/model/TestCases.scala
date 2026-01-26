package uk.co.bumblebyte.html5libtests.model

import io.circe.Decoder

case class TestCases(tests: Seq[TestCase])

object TestCases:
  given Decoder[TestCases] = Decoder.forProduct1("tests")(TestCases.apply)
