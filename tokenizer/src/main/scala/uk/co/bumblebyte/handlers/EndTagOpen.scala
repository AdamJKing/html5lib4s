package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.TokenType.{Character, EndOfFile}
import uk.co.bumblebyte.{Located, ParseError, ParseResult, Token, Tokenizer}

object EndTagOpen extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .uncons1
      .flatMap:
        case Some(c @ Cursor('>'), tail) =>
          Pull.output1(ParseError("missing-end-tag-name", c.location).asLeft).as(ParseResult(Data, tail).some)
        case Some(Cursor(ch), tail)      => ParseResult(TagName, buffer ++ Chunk(ch), tail).some.pure
        case Some(Cursor.EOF(loc), tail) => Pull
            .output(Chunk(
              ParseError("eof-before-tag-name", loc).asLeft,
              Token(Character, "<").asRight,
              Token(Character, "/").asRight,
              Token(EndOfFile, "").asRight
            ))
            .as(none)
        case Some(c @ Cursor(_), tail) => ParseResult(BogusComment, tail.cons1(c)).some.pure
