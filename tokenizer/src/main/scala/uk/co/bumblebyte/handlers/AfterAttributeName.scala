package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{ParseError, ParseResult, Token, TokenType, Tokenizer, pullInfo}

object AfterAttributeName extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .uncons1
      .flatMap:
        case Some(Cursor('\t' | '\n' | '\f' | ' '), tail) =>
          ParseResult(AfterAttributeName, Chunk.empty, tail).some.pure

        case Some(Cursor('>'), tail) => Pull.output1(Token(TokenType.StartTag, buffer.mkString_("")).asRight).as(none)
        case Some(Cursor.EOF(loc), tail) => pullInfo("EOF in AfterAttributeName state, returning error") >>
            Pull.output1(ParseError("eof-in-tag", loc).asLeft).as(none)
