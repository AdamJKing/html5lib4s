package uk.co.bumblebyte.handlers

import cats.effect.Sync
import cats.syntax.all.*
import fs2.{Chunk, Pull, Stream}
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.Cursor
import uk.co.bumblebyte.{Located, ParseError, ParseResult, Token, TokenType, Tokenizer, pullInfo}

object TagName extends Tokenizer:
  protected override def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    input
      .pull
      .uncons1
      .logged
      .flatMap:
        case Some(Cursor('\t' | '\n' | '\f' | ' '), tail) =>
          ParseResult(BeforeAttributeName, Chunk.empty, tail).some.pure
        case Some(Cursor('>'), tail) => (Pull.output1(Token(TokenType.StartTag, buffer.mkString_("")).asRight)).as(
            ParseResult(Data, Chunk.empty, tail).some
          )
        case Some(Cursor('/'), tail)     => ParseResult(SelfClosingTag, buffer, tail).some.pure
        case Some(Cursor(ch), tail)      => ParseResult(TagName, buffer ++ Chunk(ch), tail).some.pure
        case None                        => none.pure
        case Some(Cursor.EOF(loc), tail) => pullInfo("EOF in TagName state, returning error") >>
            Pull.output(Chunk(ParseError("eof-in-tag", loc).asLeft, Token(TokenType.EndOfFile, "").asRight)).as(none)
