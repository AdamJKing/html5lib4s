package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{Located, ParseError, ParseResult, Token, TokenType, Tokenizer}

object DoctypeName extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .uncons1
      .flatMap:
        case Some(Cursor('\t' | '\n' | '\f' | ' '), tail) => ParseResult(AfterDoctypeName, Chunk.empty, tail).some.pure
        case Some(Cursor('/' | '>'), tail)                => Pull
            .output1(Token(TokenType.DOCTYPE, buffer.mkString_("").toLowerCase).asRight)
            .as(ParseResult(Data, Chunk.empty, tail).some)

        case Some(Cursor(ch), tail) => ParseResult(DoctypeName, buffer ++ Chunk(ch), tail).some.pure

        case Some((Cursor.EOF(loc), tail)) => Pull
            .output(Chunk(
              Token(TokenType.DOCTYPE, buffer.mkString_("").toLowerCase).asRight,
              ParseError("eof-in-doctype", loc).asLeft
            ))
            .as(none)
        case _ => none.pure
