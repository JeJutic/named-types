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
  enrol(studentId = converter.convert(studentId))
  enrol(studentId = namedtypes.config.MapDefaultInput.convert(studentId))
  enrol(studentId = combine(another, studentId))
  enrol(convertWithImplicit(studentId))
  enrol(studentId = convertWithImplicit(studentId)(offset))
}
