package uk.co.bumblebyte

import cats.effect.Sync
import fs2.Stream.ToPull
import fs2.{Pull, Stream}
import fs2.data.json
import fs2.data.json.circe.*
import fs2.data.json.codec
import fs2.data.text.ascii.byteStreamCharLike
import io.circe.Decoder
import uk.co.bumblebyte.Token

import scala.collection.SortedMap

object CharacterReferenceTokenizer:

  // pull chunk
  //   if contains ; then try exact match
  //   else look for partial match
  //     if partial match is actually exact match, then go to legacy behaviour, else error
  //     if partial match then pull chunk, loop

  // terminate if no match

  private def loadEntitiesJson[F[_]: Sync] =
    fs2
      .io
      .readClassLoaderResource[F]("entities.json")
      .through(json.tokens)
      .through(codec.deserialize[F, SortedMap[String, Entity]])

  private def pureNamed[F[_]](toPull: ToPull[F, Char], entities: SortedMap[String, Entity]): Pull[F, Token, Nothing] =
    ???
//    def go(chunk: Chunk[Char], remaining: Stream[F, Char]): Pull[F, Token, Option[Stream[F, Char]]] =
//      // replace with lookup in prefix tree if too slow
//      val name = chunk.toString
//      entities.find((k, _) => k.startsWith(name)) match
//        case Some(foundKey, entity) if foundKey == name =>
//          if name.last != ';' then ParseResult.Failure("missing-semicolon-after-character-reference").pure
//          else Pull.output1(Token(Character, entity.characters)).as(remaining.some)
//
//        case Some(partialMatch, _) =>
//          // replace with peek/uncons dance if this proves too slow
//          remaining
//            .pull
//            .uncons1
//            .flatMap:
//              case None           => Pull.pure(none)
//              case Some(ch, tail) => go(chunk ++ Chunk(ch), tail)
//
//        case None => Pull.output1(Token(Character, name)).as(ParseResult.Success(state = AmbiguousAmpersand, none) )
//
//    go(Chunk.empty, _)

//   TODO: does not support attributes
//  def create[F[_]: {Sync}]: Stream[F, Tokenizer] = loadEntitiesJson[F].map(pureNamed)
