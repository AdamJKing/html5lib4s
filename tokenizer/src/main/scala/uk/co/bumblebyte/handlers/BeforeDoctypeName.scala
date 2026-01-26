package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.TokenType.{DOCTYPE, EndOfFile}
import uk.co.bumblebyte.{ParseError, ParseResult, Token, Tokenizer}

object BeforeDoctypeName extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .dropWhile("\t\n\f ".contains)
      .pull
      .uncons1
      .flatMap:
        case Some(Cursor(ch), tail) if ch.isUpper => ParseResult(DoctypeName, Chunk(ch.toLower), tail).some.pure
        case Some(c @ Cursor(0x0), tail)          => Pull
            .output1(ParseError("unexpected-null-character", c.location).asLeft)
            .as(ParseResult(DoctypeName, Chunk(0xfffd), tail).some)
        case Some(c @ Cursor('>'), tail) => Pull
            .output1(ParseError("missing-doctype-name", c.location).asLeft)
            .as(ParseResult(Data, Chunk(0xfffd), tail).some)
        case Some(Cursor(ch), tail)          => ParseResult(DoctypeName, Chunk(ch), tail).some.pure
        case Some(c @ Cursor.EOF(loc), tail) => Pull
            .output(Chunk(
              ParseError("eof-in-doctype", c.location).asLeft,
              Token(DOCTYPE, buffer.mkString_("").toLowerCase).asRight,
              Token(EndOfFile, "").asRight
            ))
            .as(ParseResult(Data, Chunk(0xfffd), tail).some)
