package uk.co.bumblebyte

import uk.co.bumblebyte.Located.Location

case class Token(tokenType: TokenType, value: String)

case class ParseError(code: String, line: Int, col: Int)

object ParseError:
  def apply(code: String, loc: Location): ParseError = ParseError(code, loc.line, loc.col)
