package uk.co.bumblebyte.html5libtests.model

import io.circe.Decoder
import uk.co.bumblebyte.{ParseError, Token, TokenType}

case class TestCase(
    description: String,
    input: String,
    output: List[Token],
    initialStates: List[String],
    doubleEscaped: Boolean,
    lastStartTag: Option[String],
    errors: List[ParseError]
)

object TestCase:
  given Decoder[TokenType] = Decoder[String].map(TokenType.valueOf)

  given Decoder[Token] =
    cursor =>
      for
        tokenType <- cursor.downArray.as[TokenType]
        data <- cursor.downArray.right.as[String]
      yield Token(tokenType, data)

  given Decoder[TestCase] =
    cursor =>
      given Decoder[ParseError] = Decoder.forProduct3("code", "line", "col")(ParseError.apply)

      for
        description <- cursor.get[String]("description")
        input <- cursor.get[String]("input")
        output <- cursor.get[List[Token]]("output")
        initialStates <- cursor.getOrElse[List[String]]("initialStates")(List("Data state"))
        doubleEscaped <- cursor.getOrElse[Boolean]("doubleEscaped")(false)
        lastStartTag <- cursor.get[Option[String]]("lastStartTag")
        errors <- cursor.getOrElse[List[ParseError]]("errors")(Nil)
      yield TestCase(description, input, output, initialStates, doubleEscaped, lastStartTag, errors)
