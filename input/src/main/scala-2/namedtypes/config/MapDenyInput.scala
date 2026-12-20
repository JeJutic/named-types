/*
rule = NamedTypes
NamedTypes {
  map = deny
}
*/
package namedtypes.config

object MapDenyInput {
  def enrol(studentId: Long): Unit = ()
  def convert(studentId: Long): Long = studentId

  object converter {
    def convert(studentId: Long): Long = studentId
  }

  val studentId = 1L

  enrol(convert(studentId))
  enrol(converter.convert(studentId))
}
