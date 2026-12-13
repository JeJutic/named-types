/*
rules = [NamedUnderscore, TypedWildcard]
*/
package namedtypes.patterns

object NamedUnderscoreTyped {
  final case class Student(studentId: Long, course: String)

  def bare(value: Student): Unit = value match {
    case Student(_, course) => ()// assert: TypedWildcard.patternWildcardType
  }

  def typed(value: Student): Unit = value match {
    case Student(_: Long, course) => ()
  }

  def bothTyped(value: Student): Unit = value match {
    case Student(_: Long, _: String) => ()
  }
}
