package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{ParseError, ParseResult, Token, Tokenizer, pullInfo}

object MarkupDeclarationOpen extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .unconsN("DOCTYPE".length, allowFewer = true)
      .flatMap:
        case Some(chunk, tail) =>
          val chunkAsString = chunk.mapFilter(_.char).mkString_("").toUpperCase

          if chunkAsString.contains("DOCTYPE") then
            pullInfo(s"consumed a doctype chunk").as(ParseResult(Doctype, Chunk.empty, tail).some)
          else
            pullInfo(s"did not consume a doctype chunk, found $chunkAsString instead") >>
              Pull
                .output1(ParseError("incorrectly-opened-comment", chunk.head.get.location).asLeft)
                .as(ParseResult(BogusComment, Chunk.empty, tail.consChunk(chunk)).some)

        case None => pullInfo(s"did not consume a doctype chunk, stream ended!").as(
            ParseResult(Doctype, Chunk.empty, Stream.empty).some
          )
