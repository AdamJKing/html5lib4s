package uk.co.bumblebyte

import fs2.Stream

object Located:

  case class Location(line: Int, col: Int):
    protected[Located] def nextLine: Location = Location(line + 1, 1)
    protected[Located] def nextCol: Location = Location(line, col + 1)

  extension [F[_]](value: Stream[F, Char])
    def located: Stream[F, Cursor] =
      value
        .noneTerminate
        .zipWithScan(Location(1, 1)):
          case (loc, Some('\n')) => loc.nextLine
          case (loc, value)      => loc.nextCol
        .map:
          case (maybeChar, location) => Cursor(maybeChar, location)

  case class Cursor(char: Option[Char], location: Location)

  object Cursor:
    def apply(char: Char, location: Location): Cursor = Cursor(Some(char), location)
    def unapply(cursor: Cursor): Option[Char] = cursor.char

    object EOF:
      def unapply(cursor: Cursor): Option[Location] = Option.when(cursor.char.isEmpty)(cursor.location)
