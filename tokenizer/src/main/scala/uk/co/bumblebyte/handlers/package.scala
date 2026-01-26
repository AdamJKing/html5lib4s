package uk.co.bumblebyte.handlers

import cats.syntax.all.*
import fs2.Pull
import org.typelevel.log4cats.Logger
import uk.co.bumblebyte.pullInfo

extension [F[_]: Logger, O, A](pull: Pull[F, O, A])
  def logged: Pull[F, O, A] =
    pull.flatTap: contents =>
      pullInfo(s"$contents")
