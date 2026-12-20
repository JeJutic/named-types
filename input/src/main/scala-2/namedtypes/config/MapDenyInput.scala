/*
rule = NamedTypes
NamedTypes {
  map = deny
}
*/
package namedtypes.config

object MapDenyInput {
  def enrol(studentId: String): Unit = ()
  def convert(studentId: Long): String = studentId.toString

  object converter {
    def convert(studentId: Long): String = studentId.toString
  }

  val studentId = 1L

  enrol(convert(studentId))
  enrol(converter.convert(studentId))
}
