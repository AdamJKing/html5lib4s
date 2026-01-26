package uk.co.bumblebyte

import fs2.{Chunk, Stream}
import uk.co.bumblebyte.Located.Cursor

case class ParseResult[F[_]](state: Tokenizer, buffer: Chunk[Char], tail: Stream[F, Cursor])

object ParseResult:
  def apply[F[_]](state: Tokenizer, tail: Stream[F, Cursor]): ParseResult[F] = ParseResult(state, Chunk.empty, tail)
