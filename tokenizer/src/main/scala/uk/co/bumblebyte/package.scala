package uk.co.bumblebyte

import fs2.{Pull, Stream}
import org.typelevel.log4cats.Logger

export cats.syntax.all.*
export cats.effect.syntax.all.*

def pullInfo[F[_]: Logger](message: String): Pull[F, Nothing, Unit] = Pull.eval(Logger[F].info(message))
def pullWarning[F[_]: Logger](message: String): Pull[F, Nothing, Unit] = Pull.eval(Logger[F].warn(message))
def pullError[F[_]: Logger](message: String): Pull[F, Nothing, Unit] = Pull.eval(Logger[F].error(message))
def pullDebug[F[_]: Logger](message: String): Pull[F, Nothing, Unit] = Pull.eval(Logger[F].debug(message))
