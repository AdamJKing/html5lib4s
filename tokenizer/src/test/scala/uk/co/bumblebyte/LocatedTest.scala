package uk.co.bumblebyte

import fs2.Stream
import munit.FunSuite
import uk.co.bumblebyte.Located.{Cursor, Location, located}

class LocatedTest extends FunSuite:
  test("location tracking (columns)"):
    val str = "abc"
    val result = Stream.emits(str).located.toVector

    assert(result.last.char.isEmpty, "EOF included")
    assert(result.take(str.length).forall(_.char.isDefined), "No EOF before end")

    assertEquals(
      result,
      Vector(
        Cursor('a', Location(1, 1)),
        Cursor('b', Location(1, 2)),
        Cursor('c', Location(1, 3)),
        Cursor(none, Location(1, 4))
      )
    )

  test("location tracking (lines)"):
    val str = """a
      |f
      |p""".stripMargin

    val result = Stream.emits(str).located.toVector

    assert(result.last.char.isEmpty, "EOF included")
    assert(result.take(str.length).forall(_.char.isDefined), "No EOF before end")

    assertEquals(
      result,
      Vector(
        Cursor('a', Location(1, 1)),
        Cursor('\n', Location(1, 2)),
        Cursor('f', Location(2, 1)),
        Cursor('\n', Location(2, 2)),
        Cursor('p', Location(3, 1)),
        Cursor(none, Location(3, 2))
      )
    )
