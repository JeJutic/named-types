/*
rules = [NamedPatternMatching]
NamedPatternMatching {
  mode = suffix
}
*/
package namedtypes.patterns

object NamedPatternMatchingSuffix {
  final case class Student(studentId: Long, course: String)

  def lower(value: Student): Unit = value match {
    case Student(primarystudentId, course) => ()
  }

  def upper(value: Student): Unit = value match {
    case Student(primaryStudentId, course) => ()
  }

  def exact(value: Student): Unit = value match {
    case Student(studentId, course) => ()
  }

  def bad(value: Student): Unit = value match {
    case Student(studentIdValue, course) => () // assert: NamedPatternMatching
  }
}
