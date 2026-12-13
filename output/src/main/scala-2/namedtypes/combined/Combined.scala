package namedtypes.combined

final case class Student(studentId: Long, course: String)

object Combined {
  def enrol(studentId: Long, course: String): Unit = ()

  val studentId = 1L
  val course = "CS"

  def handle(value: Student): Unit = value match {
    case Student(id, /*course*/ _) => ()
  }

  enrol(studentId = 1L, course = course)
}
