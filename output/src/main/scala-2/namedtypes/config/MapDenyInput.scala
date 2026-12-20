package namedtypes.config

object MapDenyInput {
  def enrol(studentId: String): Unit = ()
  def convert(studentId: Long): String = studentId.toString

  object converter {
    def convert(studentId: Long): String = studentId.toString
  }

  val studentId = 1L

  enrol(studentId = convert(studentId))
  enrol(studentId = converter.convert(studentId))
}
