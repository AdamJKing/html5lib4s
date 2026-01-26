package uk.co.bumblebyte

import cats.effect.Sync
import fs2.*
import org.typelevel.log4cats.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger
import uk.co.bumblebyte.Located.{Cursor, located}
import uk.co.bumblebyte.encoding.{Confidence, Encoding}
import uk.co.bumblebyte.handlers.Data

import java.nio.charset.Charset

trait Tokenizer:
  self =>

  protected def pullToken[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]]

  def emit[F[_]: Logger](token: Token): Pull[F, Either[ParseError, Token], Unit] =
    Pull.eval(Logger[F].info(s"Emitted $token")) >> Pull.output1(token.asRight)

  def error[F[_]: Logger](error: ParseError): Pull[F, Either[ParseError, Token], Unit] =
    Pull.eval(Logger[F].info(s"Emitted $error")) >> Pull.output1(error.asLeft)

  def tokenize[F[_]: Sync](
      buffer: Chunk[Char],
      input: Stream[F, Cursor]
  ): Pull[F, Either[ParseError, Token], Option[ParseResult[F]]] = pullToken(buffer, input)

object Tokenizer:
  private val utf8Marker = Chunk.byteVector(fs2.text.bom.utf8)
  private val utf16LEMarker = Chunk.byteVector(fs2.text.bom.utf16Little)
  private val utf16BEMarker = Chunk.byteVector(fs2.text.bom.utf16Big)

  def sniff[F[_]](inputStream: fs2.Stream[F, Byte]): Pull[F, (Encoding, Stream[F, Byte]), Unit] =
    inputStream
      .pull
      .uncons
      .flatMap:
        case None                   => Pull.done
        case Some(chunk, remaining) =>
          val charset =
            if chunk.startsWith(utf8Marker) then Charset.forName("UTF8").some
            else if chunk.startsWith(utf16LEMarker) then Charset.forName("UTF-16LE").some
            else if chunk.startsWith(utf16BEMarker) then Charset.forName("UTF-16BE").some
            else none

          Pull.output1:
            charset match
              case Some(charset) => (Encoding(charset, Confidence.Certain), remaining)
              case None => (Encoding(Charset.defaultCharset(), Confidence.Tentative), remaining.consChunk(chunk))

  extension (char: Char)
    private def isNonCharacter: Boolean = (char & 0xfffe) == 0xfffe || (char >= 0xfdd0 && char <= 0xfdef)

    private def isAllowedControl = char.isControl && (char.isWhitespace || char == 0x0)

  def tokenize[F[_]: Sync](encoding: Encoding)(inputStream: Stream[F, Byte]): Stream[F, Either[ParseError, Token]] =
    val asStrings = inputStream.through(fs2.text.decodeWithCharset(encoding.charset))
    val asChars = asStrings.through(fs2.text.string2char)
    val source = asChars.located

    val process = Pull.loop[F, Either[ParseError, Token], ParseResult[F]]: result =>
      result.state.tokenize(result.buffer, result.tail)

    process(ParseResult(Data, Chunk.empty, source)).stream

  def tokenize[F[_]: Sync](inputStream: Stream[F, Byte]): Stream[F, Either[ParseError, Token]] =
    given Logger[F] = Slf4jLogger.getLogger[F]

    sniff(inputStream)
      .stream
      .flatMap:
        case (encoding, stream) => Stream.eval(Logger[F].info(s"Detected encoding: ${encoding.charset.name} (${encoding
              .confidence})")) >> tokenize(encoding)(stream)
