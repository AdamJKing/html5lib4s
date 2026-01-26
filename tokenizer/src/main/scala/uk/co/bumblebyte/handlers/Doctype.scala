package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.TokenType.{DOCTYPE, EndOfFile}
import uk.co.bumblebyte.{Located, ParseError, ParseResult, Token, Tokenizer, pullInfo}

object Doctype extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .uncons1
      .flatMap:
        case Some((Cursor('\t' | '\n' | '\f' | ' '), tail)) =>
          ParseResult(BeforeDoctypeName, Chunk.empty, tail).some.pure

        case Some((c @ Cursor('>'), tail)) => ParseResult(BeforeDoctypeName, Chunk.empty, tail.cons1(c)).some.pure

        case Some(Cursor.EOF(loc), _) => pullInfo("EOF in Doctype state, returning error") >>
            Pull
              .output(Chunk(
                ParseError("eof-in-doctype", loc).asLeft,
                Token(DOCTYPE, buffer.mkString_("").toLowerCase).asRight,
                Token(EndOfFile, "").asRight
              ))
              .as(none)

        case Some(c @ Cursor(ch), _) => Pull
            .output1(ParseError("missing-whitespace-before-doctype-name", c.location).asLeft)
            .as(ParseResult(BeforeDoctypeName, input).some)
