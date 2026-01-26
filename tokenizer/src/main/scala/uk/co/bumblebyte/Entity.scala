package uk.co.bumblebyte

import io.circe.Decoder

case class Entity(codepoints: List[Int], characters: String) derives Decoder
