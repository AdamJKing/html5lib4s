package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{ParseError, ParseResult, Token, Tokenizer}

object TagOpen extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]
    
    input
      .pull
      .uncons1
      .logged
      .map:
        case Some(Cursor('!'), tail) => ParseResult(MarkupDeclarationOpen, Chunk.empty, tail).some
        case Some(Cursor('/'), tail) => ParseResult(EndTagOpen, Chunk.empty, tail).some
        case Some(cur, tail)         => ParseResult(TagName, Chunk.empty, tail.cons1(cur)).some
        case None                    => none
