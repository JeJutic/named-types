package namedtypes

import cats.{Comonad, Functor}
import shapeless.tag
import shapeless.tag.@@

object TaggedTypesModel {
  implicit def taggedFunctor[U]: Functor[* @@ U] =
    new Functor[* @@ U] {
      override def map[A, B](fa: A @@ U)(f: A => B): B @@ U =
        tag[U](f(fa))
    }

  implicit def taggedComonad[U]: Comonad[* @@ U] =
    new Comonad[* @@ U] {
      override def extract[A](fa: A @@ U): A = fa

      override def coflatten[A](fa: A @@ U): (A @@ U) @@ U =
        fa

      override def map[A, B](fa: A @@ U)(f: A => B): B @@ U =
        taggedFunctor[U].map[A, B](fa)(f)

      override def coflatMap[A, B](fa: A @@ U)(f: A @@ U => B): B @@ U =
        map(coflatten(fa))(f)
    }

  def enrol(studentId: Long @@ "studentId"): Unit = ()

  def enrol(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  ): Unit = ()

  def enrol(studentId: String @@ "studentId"): Unit = ()

  def convertStrict(
      studentId: Long @@ "studentId"
  ): String = studentId.toString

  def convert(studentId: Long): String = studentId.toString

  def convertWithImplicit(
      studentId: Long @@ "studentId"
  )(implicit offset: Long @@ "offset"): String = studentId.toString

  def combine(
      another: Long @@ "another",
      studentId: Long @@ "studentId"
  ): String = studentId.toString

  def combine(f: Int => Int, n: Int): Int = f(n)

  object converter {
    def convertStrict(
        studentId: Long @@ "studentId"
    ): String = studentId.toString

    def convert(studentId: Long): String = studentId.toString
  }

  def withValue(value: Int): Unit = ()

  def field(age: Int @@ "age"): Unit = ()

  def outer(count: Int @@ "count"): Unit = ()

  def inner(count: Int @@ "count"): Int = count

  def sum(xs: Int*): Int = xs.sum

  def curried(
      studentId: Long @@ "studentId"
  )(course: String @@ "course"): Unit = ()

  def tupleParam(
      p: (Int, Int) @@ "p",
      n: Int @@ "n" = tag["n"](0)
  ): Int = p._1

  def defaulted(
      a: Int @@ "a",
      b: Int @@ "b" = tag["b"](0)
  ): Int = a

  def applyTo(f: Int => Int): Int = f(1)

  final case class Student(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  )

  final case class Person(age: Int @@ "age") {
    def combine(other: Int @@ "other"): Int =
      age + other
  }

  val studentId: Long @@ "studentId" = tag["studentId"](1L)
  val another: Long @@ "another" = tag["another"](2L)
  implicit val offset: Long @@ "offset" = tag["offset"](0L)
  val course: String @@ "course" = tag["course"]("CS101")
  val xs: Int @@ "xs" = tag["xs"](1)
  val somebody: Person @@ "somebody" =
    tag["somebody"](Person(tag["age"](30)))
  val person: Student @@ "person" =
    tag["person"](Student(tag["studentId"](1L), tag["course"]("x")))
  val some: Option[Int] @@ "some" = tag["some"](Some(1))
  val list: List[Int] @@ "list" = tag["list"](List(1, 2, 3))
  val plus: Int @@ "plus" = tag["plus"](1 + 2)
  val plusDot: Int @@ "plusDot" = tag["plusDot"](1.+(2))
}
