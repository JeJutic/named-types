package namedtypes.patterns

object NamedUnderscoreTyped {
  final case class Student(studentId: Long, course: String)

  def bare(value: Student): Unit = value match {
    case Student(/*studentId*/ _, course) => ()
  }

  def typed(value: Student): Unit = value match {
    case Student(/*studentId*/ _: Long, course) => ()
  }

  def bothTyped(value: Student): Unit = value match {
    case Student(/*studentId*/ _: Long, /*course*/ _: String) => ()
  }
}
