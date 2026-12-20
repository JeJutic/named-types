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
  enrol(studentId = converter.convert(studentId))
  enrol(studentId = namedtypes.config.MapDefaultInput.convert(studentId))
  enrol(studentId = combine(another, studentId))
  enrol(convertWithImplicit(studentId))
  enrol(studentId = convertWithImplicit(studentId)(offset))
}
