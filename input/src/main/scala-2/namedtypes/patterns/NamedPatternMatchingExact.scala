/*
rules = [NamedPatternMatching]
NamedPatternMatching {
  mode = exact
}
*/
package namedtypes.patterns

object NamedPatternMatchingExact {
  final case class Student(studentId: Long, course: String)

  def ok(value: Student): Unit = value match {
    case Student(studentId, course) => ()
  }

  def prefix(value: Student): Unit = value match {
    case Student(studentIdValue, course) => () // assert: NamedPatternMatching
  }

  def suffix(value: Student): Unit = value match {
    case Student(primaryStudentId, course) => () // assert: NamedPatternMatching
  }
}
