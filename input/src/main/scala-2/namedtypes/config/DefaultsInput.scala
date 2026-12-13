/*
rule = NamedTypes
NamedTypes.ignoredArgumentNames = ["count"]
*/
package namedtypes.config

object DefaultsInput {
  def local(count: Int): Unit = ()

  local(1)
  val maximum = scala.math.max(1, 2)
}
