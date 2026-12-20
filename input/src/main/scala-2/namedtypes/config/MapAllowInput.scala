/*
rule = NamedTypes
NamedTypes {
  map = allow
}
*/
package namedtypes.config

object MapAllowInput {
  def enrol(studentId: Long): Unit = ()
  def convert(studentId: Long): Long = studentId
  def combine(another: Long, studentId: Long): Long = studentId

  object converter {
    def convert(studentId: Long): Long = studentId
  }

  val studentId = 1L
  val another = 2L

  enrol(convert(studentId))
  enrol(converter.convert(studentId))
  enrol(namedtypes.config.MapAllowInput.convert(studentId))
  enrol(combine(another, studentId))
}
