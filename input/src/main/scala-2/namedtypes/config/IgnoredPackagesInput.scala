/*
rule = NamedTypes
NamedTypes.ignored.packages = ["namedtypes.config.library"]
NamedTypes.ignored.argumentNames = ["count"]
*/
package namedtypes.config

import namedtypes.config.library.Library

object IgnoredPackagesInput {
  def local(count: Int): Unit = ()
  def other(amount: Int): Unit = ()

  Library.render(1)
  local(2)
  other(3)
}
