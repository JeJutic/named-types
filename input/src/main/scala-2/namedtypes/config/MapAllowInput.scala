/*
rule = NamedTypes
NamedTypes {
  map = allow
}
*/
package namedtypes.config

object MapAllowInput {
  def enrol(studentId: String): Unit = ()
  def convert(studentId: Long): String = studentId.toString
  def combine(another: Long, studentId: Long): String = studentId.toString

  object converter {
    def convert(studentId: Long): String = studentId.toString
  }

  val studentId = 1L
  val another = 2L

  enrol(convert(studentId))
  enrol(converter.convert(studentId))
  enrol(namedtypes.config.MapAllowInput.convert(studentId))
  enrol(combine(another, studentId))
}
