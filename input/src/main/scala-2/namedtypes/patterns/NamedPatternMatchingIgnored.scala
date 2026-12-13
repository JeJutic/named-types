/*
rules = [NamedPatternMatching]
NamedPatternMatching {
  mode = prefix
  ignored = ["course"]
}
*/
package namedtypes.patterns

object NamedPatternMatchingIgnored {
  final case class Student(studentId: Long, course: String)

  def ignoredField(value: Student): Unit = value match {
    case Student(studentId, anything) => ()
  }

  def notIgnored(value: Student): Unit = value match {
    case Student(id, course) => () // assert: NamedPatternMatching
  }

  def valueNoLongerIgnored(value: Option[Int]): Unit = value match {
    case Some(anything) => () // assert: NamedPatternMatching
    case None           => ()
  }
}
