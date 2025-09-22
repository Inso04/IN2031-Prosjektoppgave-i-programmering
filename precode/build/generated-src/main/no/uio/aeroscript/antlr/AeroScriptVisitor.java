// Generated from AeroScript.g4 by ANTLR 4.13.1

package no.uio.aeroscript.antlr;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link AeroScriptParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface AeroScriptVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link AeroScriptParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(AeroScriptParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link AeroScriptParser#execution}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExecution(AeroScriptParser.ExecutionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code PlusExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPlusExp(AeroScriptParser.PlusExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code TimesExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimesExp(AeroScriptParser.TimesExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code NegExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNegExp(AeroScriptParser.NegExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code NumExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNumExp(AeroScriptParser.NumExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ParentExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParentExp(AeroScriptParser.ParentExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code RangeExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRangeExp(AeroScriptParser.RangeExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MinusExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMinusExp(AeroScriptParser.MinusExpContext ctx);
	/**
	 * Visit a parse tree produced by the {@code PointExp}
	 * labeled alternative in {@link AeroScriptParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPointExp(AeroScriptParser.PointExpContext ctx);
	/**
	 * Visit a parse tree produced by {@link AeroScriptParser#point}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPoint(AeroScriptParser.PointContext ctx);
	/**
	 * Visit a parse tree produced by {@link AeroScriptParser#range}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRange(AeroScriptParser.RangeContext ctx);
}