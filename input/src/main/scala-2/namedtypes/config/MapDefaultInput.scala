/*
rule = NamedTypes
*/
package namedtypes.config

object MapDefaultInput {
  def enrol(studentId: String): Unit = ()
  def convert(studentId: Long): String = studentId.toString
  def convertWithImplicit(studentId: Long)(implicit offset: Long): String =
    (studentId + offset).toString
  def combine(another: Long, studentId: Long): String = studentId.toString

  object converter {
    def convert(studentId: Long): String = studentId.toString
  }

  implicit val offset: Long = 0L
  val studentId = 1L
  val another = 2L

  enrol(convert(studentId))
  enrol(converter.convert(studentId))
  enrol(namedtypes.config.MapDefaultInput.convert(studentId))
  enrol(combine(another, studentId))
  enrol(convertWithImplicit(studentId))
  enrol(convertWithImplicit(studentId)(offset))
}
