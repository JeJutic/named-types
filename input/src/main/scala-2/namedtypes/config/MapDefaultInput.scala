/*
rule = NamedTypes
*/
package namedtypes.config

object MapDefaultInput {
  def enrol(studentId: Long): Unit = ()
  def convert(studentId: Long): Long = studentId
  def convertWithImplicit(studentId: Long)(implicit offset: Long): Long =
    studentId + offset
  def combine(another: Long, studentId: Long): Long = studentId

  object converter {
    def convert(studentId: Long): Long = studentId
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
