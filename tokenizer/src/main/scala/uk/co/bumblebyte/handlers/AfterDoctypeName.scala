package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.TokenType.DOCTYPE
import uk.co.bumblebyte.{Located, ParseError, ParseResult, Token, Tokenizer}

object AfterDoctypeName extends Tokenizer:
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
        case None                    => none.pure
        case Some(Cursor('>'), tail) => Pull
            .output1(Token(DOCTYPE, buffer.mkString_("").toLowerCase).asRight)
            .as(ParseResult(Data, Chunk.empty, tail).some)
