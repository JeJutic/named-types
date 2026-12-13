/*
rules = [NamedPatternMatching]
*/
package namedtypes3.patterns

object NamedPatternMatchingCaseClass {
  final case class Student(studentId: Long, course: String)

  def renamed(value: Student): Unit = value match {
    case Student(studentId = sid, course = c) => ()
  }

  def positional(value: Student): Unit = value match {
    case Student(id, course) => () // assert: NamedPatternMatching
  }
}
