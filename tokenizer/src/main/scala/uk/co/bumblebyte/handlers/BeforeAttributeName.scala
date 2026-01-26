package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{ParseError, ParseResult, Token, TokenType, Tokenizer}

object BeforeAttributeName extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      tail: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    tail
      .pull
      .uncons1
      .flatMap:
        case Some(Cursor('\t' | '\n' | '\f' | ' '), tail) =>
          ParseResult(AfterAttributeName, Chunk.empty, tail).some.pure

        case Some(Cursor('>'), tail) => emit(Token(TokenType.StartTag, buffer.mkString_(""))).as(none)
